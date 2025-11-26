package com.example.schoolendserver.rental.repository;

import com.example.schoolendserver.rental.entity.Rental;
import com.example.schoolendserver.rental.entity.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByMemberId(Long memberId);

    List<Rental> findByMemberStudentId(String studentId);

    List<Rental> findByEquipmentId(Long equipmentId);

    List<Rental> findByRentalStatus(RentalStatus status);

    /**
     * 기간 중복 체크
     * - 동일 장비에 대해
     * - RESERVED 또는 RENTED 상태인 대여가
     * - 요청 기간과 겹치는지 확인
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
           "FROM Rental r " +
           "WHERE r.equipment.id = :equipmentId " +
           "AND r.rentalStatus IN ('RESERVED', 'RENTED') " +
           "AND r.startDate <= :endDate " +
           "AND r.endDate >= :startDate")
    boolean existsRentalConflict(
            @Param("equipmentId") Long equipmentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * 기간 중복 체크 (수정 시 - 자기 자신 제외)
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
           "FROM Rental r " +
           "WHERE r.equipment.id = :equipmentId " +
           "AND r.id != :rentalId " +
           "AND r.rentalStatus IN ('RESERVED', 'RENTED') " +
           "AND r.startDate <= :endDate " +
           "AND r.endDate >= :startDate")
    boolean existsRentalConflictExcludingSelf(
            @Param("equipmentId") Long equipmentId,
            @Param("rentalId") Long rentalId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * 연체 목록 조회
     */
    @Query("SELECT r FROM Rental r " +
           "WHERE r.rentalStatus = 'RENTED' " +
           "AND r.returnDate IS NULL " +
           "AND r.endDate < :currentDate")
    List<Rental> findOverdueRentals(@Param("currentDate") LocalDate currentDate);
}
