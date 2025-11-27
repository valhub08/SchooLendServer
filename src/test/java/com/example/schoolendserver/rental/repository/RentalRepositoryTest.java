package com.example.schoolendserver.rental.repository;

import com.example.schoolendserver.equipment.entity.Equipment;
import com.example.schoolendserver.equipment.entity.EquipmentStatus;
import com.example.schoolendserver.equipment.entity.Category;
import com.example.schoolendserver.equipment.repository.EquipmentRepository;
import com.example.schoolendserver.member.entity.Member;
import com.example.schoolendserver.member.entity.MemberRole;
import com.example.schoolendserver.member.repository.MemberRepository;
import com.example.schoolendserver.rental.entity.Rental;
import com.example.schoolendserver.rental.entity.RentalStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("RentalRepository 테스트")
class RentalRepositoryTest {

    @Autowired
    private RentalRepository rentalRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    private Member member;
    private Equipment equipment;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .studentId("20240001")
                .password("password")
                .name("테스트회원")
                .email("test@example.com")
                .phone("010-1234-5678")
                .role(MemberRole.STUDENT)
                .build();
        memberRepository.save(member);

        equipment = Equipment.builder()
                .name("테스트카메라")
                .category(Category.CAMERA)
                .status(EquipmentStatus.AVAILABLE)
                .description("테스트용 카메라")
                .build();
        equipmentRepository.save(equipment);
    }

    @Test
    @DisplayName("학번으로 대여 목록 조회")
    void findByMemberStudentId() {
        // given
        Rental rental = Rental.builder()
                .member(member)
                .equipment(equipment)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(7))
                .rentalStatus(RentalStatus.RESERVED)
                .build();
        rentalRepository.save(rental);

        // when
        List<Rental> rentals = rentalRepository.findByMemberStudentId("20240001");

        // then
        assertThat(rentals).hasSize(1);
        assertThat(rentals.get(0).getMember().getStudentId()).isEqualTo("20240001");
    }

    @Test
    @DisplayName("장비 ID로 대여 목록 조회")
    void findByEquipmentId() {
        // given
        Rental rental = Rental.builder()
                .member(member)
                .equipment(equipment)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(7))
                .rentalStatus(RentalStatus.RESERVED)
                .build();
        rentalRepository.save(rental);

        // when
        List<Rental> rentals = rentalRepository.findByEquipmentId(equipment.getId());

        // then
        assertThat(rentals).hasSize(1);
        assertThat(rentals.get(0).getEquipment().getId()).isEqualTo(equipment.getId());
    }

    @Test
    @DisplayName("대여 기간 중복 체크 - 중복되는 경우")
    void existsRentalConflict_WhenConflictExists() {
        // given
        LocalDate startDate = LocalDate.of(2025, 11, 20);
        LocalDate endDate = LocalDate.of(2025, 11, 30);

        Rental rental = Rental.builder()
                .member(member)
                .equipment(equipment)
                .startDate(startDate)
                .endDate(endDate)
                .rentalStatus(RentalStatus.RENTED)
                .build();
        rentalRepository.save(rental);

        LocalDate newStartDate = LocalDate.of(2025, 11, 25);
        LocalDate newEndDate = LocalDate.of(2025, 12, 5);
        boolean hasConflict = rentalRepository.existsRentalConflict(
                equipment.getId(), newStartDate, newEndDate);

        // then
        assertThat(hasConflict).isTrue();
    }

    @Test
    @DisplayName("대여 기간 중복 체크 - 중복되지 않는 경우")
    void existsRentalConflict_WhenNoConflict() {
        // given
        LocalDate startDate = LocalDate.of(2025, 11, 1);
        LocalDate endDate = LocalDate.of(2025, 11, 10);

        Rental rental = Rental.builder()
                .member(member)
                .equipment(equipment)
                .startDate(startDate)
                .endDate(endDate)
                .rentalStatus(RentalStatus.RENTED)
                .build();
        rentalRepository.save(rental);

        // when - 기간이 겹치지 않는 예약 시도
        LocalDate newStartDate = LocalDate.of(2025, 11, 15);
        LocalDate newEndDate = LocalDate.of(2025, 11, 25);
        boolean hasConflict = rentalRepository.existsRentalConflict(
                equipment.getId(), newStartDate, newEndDate);

        // then
        assertThat(hasConflict).isFalse();
    }

    @Test
    @DisplayName("연체 목록 조회")
    void findOverdueRentals() {
        // given - 연체된 대여 (반납 예정일이 지남)
        Rental overdueRental = Rental.builder()
                .member(member)
                .equipment(equipment)
                .startDate(LocalDate.now().minusDays(10))
                .endDate(LocalDate.now().minusDays(3)) // 3일 전 반납 예정
                .rentalStatus(RentalStatus.RENTED)
                .build();
        rentalRepository.save(overdueRental);

        // when
        List<Rental> overdueRentals = rentalRepository.findOverdueRentals(LocalDate.now());

        // then
        assertThat(overdueRentals).hasSize(1);
        assertThat(overdueRentals.get(0).getEndDate()).isBefore(LocalDate.now());
    }

    @Test
    @DisplayName("대여 상태로 조회")
    void findByRentalStatus() {
        // given
        Rental rental1 = Rental.builder()
                .member(member)
                .equipment(equipment)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(7))
                .rentalStatus(RentalStatus.RESERVED)
                .build();
        rentalRepository.save(rental1);

        // when
        List<Rental> reservedRentals = rentalRepository.findByRentalStatus(RentalStatus.RESERVED);

        // then
        assertThat(reservedRentals).isNotEmpty();
        assertThat(reservedRentals).allMatch(r -> r.getRentalStatus() == RentalStatus.RESERVED);
    }
}
