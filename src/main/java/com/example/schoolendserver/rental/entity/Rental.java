package com.example.schoolendserver.rental.entity;

import com.example.schoolendserver.equipment.entity.Equipment;
import com.example.schoolendserver.global.common.BaseTimeEntity;
import com.example.schoolendserver.member.entity.Member;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "rental")
@SQLRestriction("deleted = false")
public class Rental extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    private LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RentalStatus rentalStatus;

    @Column(nullable = false)
    private Boolean deleted = false;

    @Column
    private LocalDateTime deletedAt;

    @Builder
    public Rental(Member member, Equipment equipment, LocalDate startDate,
                  LocalDate endDate, LocalDate returnDate, RentalStatus rentalStatus) {
        this.member = member;
        this.equipment = equipment;
        this.startDate = startDate;
        this.endDate = endDate;
        this.returnDate = returnDate;
        this.rentalStatus = rentalStatus != null ? rentalStatus : RentalStatus.RESERVED;
    }

    public void updateStatus(RentalStatus status) {
        this.rentalStatus = status;
    }

    public void processReturn(LocalDate returnDate) {
        this.returnDate = returnDate;
        this.rentalStatus = RentalStatus.RETURNED;
    }

    public void processPickup() {
        this.rentalStatus = RentalStatus.RENTED;
    }

    public boolean isOverdue(LocalDate currentDate) {
        return this.returnDate == null &&
               this.rentalStatus == RentalStatus.RENTED &&
               currentDate.isAfter(this.endDate);
    }

    public void delete() {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
    }
}
