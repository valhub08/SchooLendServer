package com.example.schoolendserver.rental.dto;

import com.example.schoolendserver.rental.entity.RentalStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "대여 응답")
public class RentalResponse {

    @Schema(description = "대여 ID", example = "1")
    private Long id;

    @Schema(description = "학번", example = "20240101")
    private String studentId;

    @Schema(description = "회원 이름", example = "홍길동")
    private String memberName;

    @Schema(description = "장비 ID", example = "1")
    private Long equipmentId;

    @Schema(description = "장비명", example = "Canon EOS R5")
    private String equipmentName;

    @Schema(description = "대여 시작일", example = "2025-01-15")
    private LocalDate startDate;

    @Schema(description = "반납 예정일", example = "2025-01-20")
    private LocalDate endDate;

    @Schema(description = "실제 반납일", example = "2025-01-19")
    private LocalDate returnDate;

    @Schema(description = "대여 상태", example = "RENTED")
    private RentalStatus rentalStatus;

    @Schema(description = "생성일시")
    private LocalDateTime createdAt;

    @Schema(description = "수정일시")
    private LocalDateTime updatedAt;
}
