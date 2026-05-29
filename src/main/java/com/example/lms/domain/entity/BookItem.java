package com.example.lms.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

@Data
@TableName("book_item")
public class BookItem {

    @TableId(type = IdType.ASSIGN_ID)
    private Long itemId;

    private String isbn;
    private Integer status;

    @Version
    private Integer version;
}
