package com.example.schoolendserver.rental.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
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
@Schema(description = "대여 예약 요청")
public class RentalCreateRequest {

    @NotNull(message = "학번은 필수입니다.")
    @Schema(description = "학번", example = "20240101")
    private String studentId;

    @NotNull(message = "장비 ID는 필수입니다.")
    @Schema(description = "장비 ID", example = "1")
    private Long equipmentId;

    @NotNull(message = "대여 시작일은 필수입니다.")
    @FutureOrPresent(message = "대여 시작일은 현재 또는 미래 날짜여야 합니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "대여 시작일", example = "2025-01-15")
    private LocalDate startDate;

    @NotNull(message = "반납 예정일은 필수입니다.")
    @Future(message = "반납 예정일은 미래 날짜여야 합니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "반납 예정일", example = "2025-01-20")
    private LocalDate endDate;
}
