package com.example.schoolendserver.rental.service;

import com.example.schoolendserver.equipment.entity.Equipment;
import com.example.schoolendserver.equipment.entity.EquipmentStatus;
import com.example.schoolendserver.equipment.repository.EquipmentRepository;
import com.example.schoolendserver.global.exception.BusinessException;
import com.example.schoolendserver.global.exception.ErrorCode;
import com.example.schoolendserver.member.entity.Member;
import com.example.schoolendserver.member.repository.MemberRepository;
import com.example.schoolendserver.rental.dto.RentalCreateRequest;
import com.example.schoolendserver.rental.dto.RentalResponse;
import com.example.schoolendserver.rental.entity.Rental;
import com.example.schoolendserver.rental.entity.RentalStatus;
import com.example.schoolendserver.rental.mapper.RentalMapper;
import com.example.schoolendserver.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RentalServiceImpl implements RentalService {

    private final RentalRepository rentalRepository;
    private final MemberRepository memberRepository;
    private final EquipmentRepository equipmentRepository;
    private final RentalMapper rentalMapper;

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public RentalResponse createRental(RentalCreateRequest request) {
        // 1. 대여 기간 유효성 검증
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessException(ErrorCode.INVALID_RENTAL_PERIOD, "반납 예정일이 대여 시작일보다 빠를 수 없습니다.");
        }

        // 2. 회원 존재 여부 확인
        Member member = memberRepository.findByStudentId(request.getStudentId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        // 3. 장비 존재 여부 및 물리적 상태 확인
        Equipment equipment = equipmentRepository.findById(request.getEquipmentId())
                .orElseThrow(() -> new BusinessException(ErrorCode.EQUIPMENT_NOT_FOUND));

        // 정비 중인 장비는 예약 불가
        if (equipment.getStatus() == EquipmentStatus.MAINTENANCE) {
            throw new BusinessException(ErrorCode.EQUIPMENT_NOT_AVAILABLE, "정비 중인 장비는 예약할 수 없습니다.");
        }

        // 4. 기간 중복 체크
        boolean hasConflict = rentalRepository.existsRentalConflict(
                equipment.getId(),
                request.getStartDate(),
                request.getEndDate()
        );

        if (hasConflict) {
            throw new BusinessException(ErrorCode.RENTAL_PERIOD_CONFLICT,
                    "해당 기간에 이미 예약 또는 대여 중인 장비입니다.");
        }

        // 5. 대여 예약 생성
        Rental rental = Rental.builder()
                .member(member)
                .equipment(equipment)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .rentalStatus(RentalStatus.RESERVED)
                .build();

        Rental savedRental = rentalRepository.save(rental);

        // 6. 예약 완료 (장비는 실제 수령 시 RENTED로 변경됨)
        log.info("대여 예약 완료: 회원={}, 장비={}, 기간={} ~ {}",
                member.getName(), equipment.getName(),
                request.getStartDate(), request.getEndDate());

        return rentalMapper.toResponse(savedRental);
    }

    @Override
    public List<RentalResponse> getAllRentals() {
        List<Rental> rentals = rentalRepository.findAll();
        return rentalMapper.toResponseList(rentals);
    }

    @Override
    public RentalResponse getRentalById(Long id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_NOT_FOUND));
        return rentalMapper.toResponse(rental);
    }

    @Override
    @Transactional
    public RentalResponse processPickup(Long id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_NOT_FOUND));

        if (rental.getRentalStatus() != RentalStatus.RESERVED) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "예약 상태가 아닙니다.");
        }

        // Rental 상태 변경
        rental.processPickup();

        // Equipment 상태를 RENTED로 변경
        Equipment equipment = rental.getEquipment();
        equipment.updateStatus(EquipmentStatus.RENTED);

        log.info("장비 수령 완료: 대여 ID={}, 장비={}", id, equipment.getName());

        return rentalMapper.toResponse(rental);
    }

    @Override
    @Transactional
    public RentalResponse processReturn(Long id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_NOT_FOUND));

        if (rental.getRentalStatus() == RentalStatus.RETURNED) {
            throw new BusinessException(ErrorCode.ALREADY_RETURNED);
        }

        if (rental.getRentalStatus() != RentalStatus.RENTED &&
            rental.getRentalStatus() != RentalStatus.OVERDUE) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "대여 중 또는 연체 상태가 아닙니다.");
        }

        rental.processReturn(LocalDate.now());

        // 장비 상태를 다시 사용 가능으로 변경
        Equipment equipment = rental.getEquipment();
        equipment.updateStatus(EquipmentStatus.AVAILABLE);

        // 반납 완료 후 소프트 삭제 (목록에서 제거)
        rental.delete();

        log.info("장비 반납 완료 (소프트 삭제): 대여 ID={}, 반납일={}", id, LocalDate.now());

        return rentalMapper.toResponse(rental);
    }

    @Override
    @Transactional
    public void cancelRental(Long id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_NOT_FOUND));

        if (rental.getRentalStatus() != RentalStatus.RESERVED) {
            throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "예약 상태인 경우만 취소할 수 있습니다.");
        }

        // 예약 취소 (소프트 삭제)
        rental.delete();
        log.info("예약 취소 완료 (소프트 삭제): 대여 ID={}, 장비={}", id, rental.getEquipment().getName());
    }

    @Override
    public List<RentalResponse> getRentalsByStudentId(String studentId) {
        // 회원 존재 여부 확인
        memberRepository.findByStudentId(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        List<Rental> rentals = rentalRepository.findByMemberStudentId(studentId);
        return rentalMapper.toResponseList(rentals);
    }

    @Override
    @Transactional
    public List<RentalResponse> getOverdueRentals() {
        List<Rental> overdueRentals = rentalRepository.findOverdueRentals(LocalDate.now());

        // 연체 상태로 업데이트
        overdueRentals.forEach(rental -> {
            if (rental.getRentalStatus() == RentalStatus.RENTED) {
                rental.updateStatus(RentalStatus.OVERDUE);
                log.warn("연체 처리: 대여 ID={}, 회원={}, 장비={}, 반납 예정일={}",
                        rental.getId(), rental.getMember().getName(),
                        rental.getEquipment().getName(), rental.getEndDate());
            }
        });

        return rentalMapper.toResponseList(overdueRentals);
    }
}
