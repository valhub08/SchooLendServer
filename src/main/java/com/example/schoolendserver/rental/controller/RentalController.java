package com.example.schoolendserver.rental.controller;

import com.example.schoolendserver.global.common.ApiResponse;
import com.example.schoolendserver.rental.dto.RentalCreateRequest;
import com.example.schoolendserver.rental.dto.RentalResponse;
import com.example.schoolendserver.rental.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Rental", description = "대여 관리 API")
@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @Operation(summary = "대여 예약", description = "장비를 예약합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<RentalResponse>> createRental(
            @Valid @RequestBody RentalCreateRequest request) {
        RentalResponse response = rentalService.createRental(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "대여 예약이 완료되었습니다."));
    }

    @Operation(summary = "대여 목록 조회", description = "모든 대여 목록을 조회합니다. (관리자)")
    @GetMapping
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getAllRentals() {
        List<RentalResponse> responses = rentalService.getAllRentals();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @Operation(summary = "대여 상세 조회", description = "특정 대여의 상세 정보를 조회합니다.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RentalResponse>> getRentalById(@PathVariable Long id) {
        RentalResponse response = rentalService.getRentalById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "장비 수령 처리", description = "예약된 장비를 수령 처리합니다.")
    @PatchMapping("/{id}/pickup")
    public ResponseEntity<ApiResponse<RentalResponse>> processPickup(@PathVariable Long id) {
        RentalResponse response = rentalService.processPickup(id);
        return ResponseEntity.ok(ApiResponse.success(response, "장비 수령이 완료되었습니다."));
    }

    @Operation(summary = "장비 반납 처리", description = "대여 중인 장비를 반납 처리합니다.")
    @PatchMapping("/{id}/return")
    public ResponseEntity<ApiResponse<RentalResponse>> processReturn(@PathVariable Long id) {
        RentalResponse response = rentalService.processReturn(id);
        return ResponseEntity.ok(ApiResponse.success(response, "장비 반납이 완료되었습니다."));
    }

    @Operation(summary = "예약 취소", description = "예약을 취소합니다.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelRental(@PathVariable Long id) {
        rentalService.cancelRental(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success(null, "예약이 취소되었습니다."));
    }

    @Operation(summary = "내 대여 내역 조회", description = "특정 회원의 대여 내역을 조회합니다.")
    @GetMapping("/members/{studentId}")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getRentalsByStudentId(
            @PathVariable String studentId) {
        List<RentalResponse> responses = rentalService.getRentalsByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @Operation(summary = "연체 목록 조회", description = "연체된 대여 목록을 조회합니다. (관리자)")
    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getOverdueRentals() {
        List<RentalResponse> responses = rentalService.getOverdueRentals();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
}
