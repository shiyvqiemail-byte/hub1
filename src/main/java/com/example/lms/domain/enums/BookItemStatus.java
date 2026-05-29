package com.example.lms.domain.enums;

import lombok.Getter;

@Getter
public enum BookItemStatus {
    AVAILABLE(0),
    BORROWED(1),
    MAINTENANCE(2),
    LOST(3);

    private final int code;

    BookItemStatus(int code) {
        this.code = code;
    }
}
