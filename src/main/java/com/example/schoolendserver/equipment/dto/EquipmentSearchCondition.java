package com.example.schoolendserver.equipment.dto;

import com.example.schoolendserver.equipment.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "장비 검색 조건")
public class EquipmentSearchCondition {

    @Schema(description = "카테고리", example = "CAMERA")
    private Category category;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "대여 시작일", example = "2025-01-15")
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "대여 종료일", example = "2025-01-20")
    private LocalDate endDate;
}