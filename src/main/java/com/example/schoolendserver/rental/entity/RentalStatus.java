package com.example.schoolendserver.rental.entity;

public enum RentalStatus {
    RESERVED,   // 예약됨
    RENTED,     // 대여 중
    RETURNED,   // 반납 완료
    OVERDUE     // 연체
}
