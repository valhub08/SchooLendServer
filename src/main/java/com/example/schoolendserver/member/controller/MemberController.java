package com.example.schoolendserver.member.controller;

import com.example.schoolendserver.global.common.ApiResponse;
import com.example.schoolendserver.member.dto.MemberCreateRequest;
import com.example.schoolendserver.member.dto.MemberResponse;
import com.example.schoolendserver.member.dto.MemberUpdateRequest;
import com.example.schoolendserver.member.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Member", description = "회원 관리 API")
@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @Operation(summary = "회원 가입", description = "새로운 회원을 등록합니다.")
    @PostMapping
    public ResponseEntity<ApiResponse<MemberResponse>> createMember(
            @Valid @RequestBody MemberCreateRequest request) {
        MemberResponse response = memberService.createMember(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "회원 가입이 완료되었습니다."));
    }

    @Operation(summary = "회원 목록 조회", description = "모든 회원 목록을 조회합니다. (관리자)")
    @GetMapping
    public ResponseEntity<ApiResponse<List<MemberResponse>>> getAllMembers() {
        List<MemberResponse> responses = memberService.getAllMembers();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @Operation(summary = "회원 상세 조회", description = "특정 회원의 상세 정보를 조회합니다.")
    @GetMapping("/{studentId}")
    public ResponseEntity<ApiResponse<MemberResponse>> getMemberByStudentId(@PathVariable String studentId) {
        MemberResponse response = memberService.getMemberByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "회원 정보 수정", description = "회원 정보를 수정합니다.")
    @PutMapping("/{studentId}")
    public ResponseEntity<ApiResponse<MemberResponse>> updateMember(
            @PathVariable String studentId,
            @Valid @RequestBody MemberUpdateRequest request) {
        MemberResponse response = memberService.updateMember(studentId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "회원 정보가 수정되었습니다."));
    }

    @Operation(summary = "회원 탈퇴", description = "회원을 삭제합니다.")
    @DeleteMapping("/{studentId}")
    public ResponseEntity<ApiResponse<Void>> deleteMember(@PathVariable String studentId) {
        memberService.deleteMember(studentId);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success(null, "회원 탈퇴가 완료되었습니다."));
    }
}
