package com.example.schoolendserver.rental.service;

import com.example.schoolendserver.equipment.entity.Equipment;
import com.example.schoolendserver.equipment.entity.EquipmentStatus;
import com.example.schoolendserver.equipment.entity.Category;
import com.example.schoolendserver.equipment.repository.EquipmentRepository;
import com.example.schoolendserver.global.exception.BusinessException;
import com.example.schoolendserver.global.exception.ErrorCode;
import com.example.schoolendserver.member.entity.Member;
import com.example.schoolendserver.member.entity.MemberRole;
import com.example.schoolendserver.member.repository.MemberRepository;
import com.example.schoolendserver.rental.dto.RentalCreateRequest;
import com.example.schoolendserver.rental.dto.RentalResponse;
import com.example.schoolendserver.rental.entity.Rental;
import com.example.schoolendserver.rental.entity.RentalStatus;
import com.example.schoolendserver.rental.mapper.RentalMapper;
import com.example.schoolendserver.rental.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("RentalService 테스트")
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private RentalMapper rentalMapper;

    @InjectMocks
    private RentalServiceImpl rentalService;

    private Member member;
    private Equipment equipment;
    private Rental rental;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .studentId("20240001")
                .password("password")
                .name("테스트회원")
                .email("test@example.com")
                .role(MemberRole.STUDENT)
                .build();

        equipment = Equipment.builder()
                .name("테스트카메라")
                .category(Category.CAMERA)
                .status(EquipmentStatus.AVAILABLE)
                .description("테스트용 카메라")
                .build();

        rental = Rental.builder()
                .member(member)
                .equipment(equipment)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(7))
                .rentalStatus(RentalStatus.RESERVED)
                .build();
    }

    @Test
    @DisplayName("대여 예약 성공")
    void createRental_Success() {
        // given
        RentalCreateRequest request = new RentalCreateRequest();
        request.setStudentId("20240001");
        request.setEquipmentId(1L);
        request.setStartDate(LocalDate.now());
        request.setEndDate(LocalDate.now().plusDays(7));

        given(memberRepository.findByStudentId(anyString())).willReturn(Optional.of(member));
        given(equipmentRepository.findById(anyLong())).willReturn(Optional.of(equipment));
        given(rentalRepository.existsRentalConflict(anyLong(), any(), any())).willReturn(false);
        given(rentalRepository.save(any(Rental.class))).willReturn(rental);
        given(rentalMapper.toResponse(any(Rental.class))).willReturn(new RentalResponse());

        // when
        RentalResponse response = rentalService.createRental(request);

        // then
        assertThat(response).isNotNull();
        verify(rentalRepository).save(any(Rental.class));
    }

    @Test
    @DisplayName("대여 예약 실패 - 회원 없음")
    void createRental_MemberNotFound() {
        // given
        RentalCreateRequest request = new RentalCreateRequest();
        request.setStudentId("99999999");
        request.setEquipmentId(1L);
        request.setStartDate(LocalDate.now());
        request.setEndDate(LocalDate.now().plusDays(7));

        given(memberRepository.findByStudentId(anyString())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> rentalService.createRental(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.MEMBER_NOT_FOUND);
    }

    @Test
    @DisplayName("대여 예약 실패 - 장비 없음")
    void createRental_EquipmentNotFound() {
        // given
        RentalCreateRequest request = new RentalCreateRequest();
        request.setStudentId("20240001");
        request.setEquipmentId(999L);
        request.setStartDate(LocalDate.now());
        request.setEndDate(LocalDate.now().plusDays(7));

        given(memberRepository.findByStudentId(anyString())).willReturn(Optional.of(member));
        given(equipmentRepository.findById(anyLong())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> rentalService.createRental(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.EQUIPMENT_NOT_FOUND);
    }

    @Test
    @DisplayName("대여 예약 실패 - 정비 중인 장비")
    void createRental_EquipmentInMaintenance() {
        // given
        equipment.updateStatus(EquipmentStatus.MAINTENANCE);

        RentalCreateRequest request = new RentalCreateRequest();
        request.setStudentId("20240001");
        request.setEquipmentId(1L);
        request.setStartDate(LocalDate.now());
        request.setEndDate(LocalDate.now().plusDays(7));

        given(memberRepository.findByStudentId(anyString())).willReturn(Optional.of(member));
        given(equipmentRepository.findById(anyLong())).willReturn(Optional.of(equipment));

        // when & then
        assertThatThrownBy(() -> rentalService.createRental(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.EQUIPMENT_NOT_AVAILABLE);
    }

    @Test
    @DisplayName("대여 예약 실패 - 기간 중복")
    void createRental_PeriodConflict() {
        // given
        RentalCreateRequest request = new RentalCreateRequest();
        request.setStudentId("20240001");
        request.setEquipmentId(1L);
        request.setStartDate(LocalDate.now());
        request.setEndDate(LocalDate.now().plusDays(7));

        given(memberRepository.findByStudentId(anyString())).willReturn(Optional.of(member));
        given(equipmentRepository.findById(anyLong())).willReturn(Optional.of(equipment));
        given(rentalRepository.existsRentalConflict(anyLong(), any(), any())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> rentalService.createRental(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.RENTAL_PERIOD_CONFLICT);
    }

    @Test
    @DisplayName("대여 예약 실패 - 잘못된 기간")
    void createRental_InvalidPeriod() {
        // given
        RentalCreateRequest request = new RentalCreateRequest();
        request.setStudentId("20240001");
        request.setEquipmentId(1L);
        request.setStartDate(LocalDate.now().plusDays(7));
        request.setEndDate(LocalDate.now()); // 반납일이 시작일보다 빠름

        // when & then
        assertThatThrownBy(() -> rentalService.createRental(request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_RENTAL_PERIOD);
    }

    @Test
    @DisplayName("장비 수령 처리 성공")
    void processPickup_Success() {
        // given
        given(rentalRepository.findById(anyLong())).willReturn(Optional.of(rental));
        given(rentalMapper.toResponse(any(Rental.class))).willReturn(new RentalResponse());

        // when
        RentalResponse response = rentalService.processPickup(1L);

        // then
        assertThat(response).isNotNull();
        assertThat(rental.getRentalStatus()).isEqualTo(RentalStatus.RENTED);
        assertThat(equipment.getStatus()).isEqualTo(EquipmentStatus.RENTED);
    }

    @Test
    @DisplayName("장비 반납 처리 성공")
    void processReturn_Success() {
        // given
        rental.processPickup();
        equipment.updateStatus(EquipmentStatus.RENTED);

        given(rentalRepository.findById(anyLong())).willReturn(Optional.of(rental));
        given(rentalMapper.toResponse(any(Rental.class))).willReturn(new RentalResponse());

        // when
        RentalResponse response = rentalService.processReturn(1L);

        // then
        assertThat(response).isNotNull();
        assertThat(rental.getRentalStatus()).isEqualTo(RentalStatus.RETURNED);
        assertThat(equipment.getStatus()).isEqualTo(EquipmentStatus.AVAILABLE);
    }

    @Test
    @DisplayName("예약 취소 성공")
    void cancelRental_Success() {
        // given
        given(rentalRepository.findById(anyLong())).willReturn(Optional.of(rental));

        // when
        rentalService.cancelRental(1L);

        // then
        verify(rentalRepository).findById(anyLong());
    }
}
