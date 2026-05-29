package com.example.lms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lms.domain.entity.BookItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface BookItemMapper extends BaseMapper<BookItem> {

    @Select("""
        SELECT item_id, isbn, status, version
        FROM book_item
        WHERE isbn = #{isbn}
          AND status = 0
        ORDER BY item_id ASC
        LIMIT 1
        """)
    BookItem selectOneAvailableItem(@Param("isbn") String isbn);

    @Select("""
        SELECT COUNT(1)
        FROM book_item
        WHERE isbn = #{isbn}
          AND status = 0
        """)
    int countAvailableStock(@Param("isbn") String isbn);

    @Update("""
        UPDATE book_item
        SET status = 1,
            version = version + 1
        WHERE item_id = #{itemId}
          AND status = 0
          AND version = #{version}
        """)
    int borrowByOptimisticLock(@Param("itemId") Long itemId, @Param("version") Integer version);

    @Update("""
        UPDATE book_item
        SET status = 0,
            version = version + 1
        WHERE item_id = #{itemId}
          AND status = 1
          AND version = #{version}
        """)
    int returnByOptimisticLock(@Param("itemId") Long itemId, @Param("version") Integer version);
}
