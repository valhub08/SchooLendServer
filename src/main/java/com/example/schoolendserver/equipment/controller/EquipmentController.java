package com.example.schoolendserver.equipment.controller;

import com.example.schoolendserver.equipment.dto.*;
import com.example.schoolendserver.equipment.entity.EquipmentStatus;
import com.example.schoolendserver.equipment.service.EquipmentService;
import com.example.schoolendserver.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Equipment", description = "장비 관리 API")
@RestController
@RequestMapping("/api/equipments")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;

    @Operation(summary = "장비 등록", description = "새로운 장비를 등록합니다. (관리자)")
    @PostMapping
    public ResponseEntity<ApiResponse<EquipmentResponse>> createEquipment(
            @Valid @RequestBody EquipmentCreateRequest request) {
        EquipmentResponse response = equipmentService.createEquipment(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "장비 등록이 완료되었습니다."));
    }

    @Operation(summary = "장비 목록 조회", description = "모든 장비 목록을 조회합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<List<EquipmentResponse>>> getAllEquipments() {
        List<EquipmentResponse> responses = equipmentService.getAllEquipments();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @Operation(summary = "장비 상세 조회", description = "특정 장비의 상세 정보를 조회합니다.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EquipmentResponse>> getEquipmentById(@PathVariable Long id) {
        EquipmentResponse response = equipmentService.getEquipmentById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "장비 정보 수정", description = "장비 정보를 수정합니다. (관리자)")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EquipmentResponse>> updateEquipment(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentUpdateRequest request) {
        EquipmentResponse response = equipmentService.updateEquipment(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "장비 정보가 수정되었습니다."));
    }

    @Operation(summary = "장비 삭제", description = "장비를 삭제합니다. (관리자)")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success(null, "장비 삭제가 완료되었습니다."));
    }

    @Operation(summary = "대여 가능 장비 검색", description = "카테고리 및 기간별로 대여 가능한 장비를 검색합니다.")
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<EquipmentResponse>>> searchAvailableEquipments(
            @ModelAttribute EquipmentSearchCondition condition) {
        List<EquipmentResponse> responses = equipmentService.searchAvailableEquipments(condition);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @Operation(summary = "장비 상태 변경", description = "장비의 상태를 변경합니다. (관리자)")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<EquipmentResponse>> updateEquipmentStatus(
            @PathVariable Long id,
            @RequestParam EquipmentStatus status) {
        EquipmentResponse response = equipmentService.updateEquipmentStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(response, "장비 상태가 변경되었습니다."));
    }
}
