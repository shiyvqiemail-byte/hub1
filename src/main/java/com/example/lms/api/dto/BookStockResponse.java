package com.example.lms.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BookStockResponse {

    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private String coverUrl;
    private Integer totalStock;
    private Integer availableStock;
    private Integer borrowedStock;
    private Integer maintenanceStock;
    private Integer lostStock;
}
