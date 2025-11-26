package com.example.schoolendserver.global.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    // Member
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "M001", "회원을 찾을 수 없습니다."),
    DUPLICATE_STUDENT_ID(HttpStatus.CONFLICT, "M002", "이미 등록된 학번입니다."),

    // Equipment
    EQUIPMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "E001", "장비를 찾을 수 없습니다."),
    EQUIPMENT_NOT_AVAILABLE(HttpStatus.CONFLICT, "E002", "대여 불가능한 장비입니다."),

    // Rental
    RENTAL_NOT_FOUND(HttpStatus.NOT_FOUND, "R001", "대여 정보를 찾을 수 없습니다."),
    RENTAL_PERIOD_CONFLICT(HttpStatus.CONFLICT, "R002", "대여 기간이 중복됩니다."),
    INVALID_RENTAL_PERIOD(HttpStatus.BAD_REQUEST, "R003", "잘못된 대여 기간입니다."),
    ALREADY_RETURNED(HttpStatus.BAD_REQUEST, "R004", "이미 반납된 장비입니다."),

    // Security
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "S001", "접근 권한이 없습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "S002", "인증이 필요합니다."),

    // Common
    INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "C001", "잘못된 입력값입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C002", "서버 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}
