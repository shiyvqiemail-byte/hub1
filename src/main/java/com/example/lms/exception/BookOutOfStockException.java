package com.example.lms.exception;

public class BookOutOfStockException extends BusinessException {

    public BookOutOfStockException(String message) {
        super("BOOK_OUT_OF_STOCK", message);
    }
}
