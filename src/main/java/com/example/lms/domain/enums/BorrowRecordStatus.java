package com.example.lms.domain.enums;

import lombok.Getter;

@Getter
public enum BorrowRecordStatus {
    BORROWING(0),
    RETURNED(1),
    OVERDUE(2);

    private final int code;

    BorrowRecordStatus(int code) {
        this.code = code;
    }
}
