package com.example.schoolendserver.equipment.repository;

import com.example.schoolendserver.equipment.entity.Category;
import com.example.schoolendserver.equipment.entity.Equipment;
import com.example.schoolendserver.equipment.entity.EquipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    List<Equipment> findByStatus(EquipmentStatus status);

    List<Equipment> findByCategory(Category category);

    List<Equipment> findByCategoryAndStatus(Category category, EquipmentStatus status);

    /**
     * 특정 기간에 대여 가능한 장비 검색
     * - 상태가 AVAILABLE이거나
     * - 해당 기간에 예약/대여가 없는 장비
     */
    @Query("SELECT e FROM Equipment e " +
           "WHERE e.status = 'AVAILABLE' " +
           "AND (:category IS NULL OR e.category = :category) " +
           "AND NOT EXISTS (" +
           "  SELECT r FROM Rental r " +
           "  WHERE r.equipment = e " +
           "  AND r.rentalStatus IN ('RESERVED', 'RENTED') " +
           "  AND r.startDate <= :endDate " +
           "  AND r.endDate >= :startDate" +
           ")")
    List<Equipment> findAvailableEquipments(
            @Param("category") Category category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
