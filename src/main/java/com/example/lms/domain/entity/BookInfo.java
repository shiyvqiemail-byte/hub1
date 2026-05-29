package com.example.lms.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("book_info")
public class BookInfo {

    @TableId(type = IdType.INPUT)
    private String isbn;

    private String title;
    private String author;
    private String publisher;
    private String coverUrl;
    private Integer totalStock;
}
