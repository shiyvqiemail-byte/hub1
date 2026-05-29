package com.example.lms.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BookItemResponse {

    private Long itemId;
    private String isbn;
    private Integer status;
    private Integer version;
}
