package com.example.lms.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.lms.api.dto.BookCreateRequest;
import com.example.lms.api.dto.BookItemResponse;
import com.example.lms.api.dto.BookStockResponse;
import com.example.lms.api.dto.BookUpdateRequest;
import com.example.lms.domain.entity.BookInfo;
import com.example.lms.domain.entity.BookItem;
import com.example.lms.domain.enums.BookItemStatus;
import com.example.lms.exception.BusinessException;
import com.example.lms.mapper.BookInfoMapper;
import com.example.lms.mapper.BookItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookInfoMapper bookInfoMapper;
    private final BookItemMapper bookItemMapper;

    @Transactional(rollbackFor = Exception.class)
    public BookInfo create(BookCreateRequest request) {
        if (bookInfoMapper.selectById(request.getIsbn()) != null) {
            throw new BusinessException("BOOK_ALREADY_EXISTS", "图书ISBN已存在");
        }

        BookInfo book = new BookInfo();
        BeanUtils.copyProperties(request, book);
        bookInfoMapper.insert(book);

        for (int i = 0; i < request.getTotalStock(); i++) {
            BookItem item = new BookItem();
            item.setIsbn(request.getIsbn());
            item.setStatus(BookItemStatus.AVAILABLE.getCode());
            item.setVersion(0);
            bookItemMapper.insert(item);
        }

        return book;
    }

    public BookInfo getByIsbn(String isbn) {
        BookInfo book = bookInfoMapper.selectById(isbn);
        if (book == null) {
            throw new BusinessException("BOOK_NOT_FOUND", "图书不存在");
        }
        return book;
    }

    public List<BookInfo> list() {
        return bookInfoMapper.selectList(null);
    }

    public List<BookStockResponse> listWithStock() {
        return bookInfoMapper.selectList(null)
            .stream()
            .map(this::toStockResponse)
            .toList();
    }

    public List<BookItemResponse> listItems(String isbn) {
        getByIsbn(isbn);
        return bookItemMapper.selectList(Wrappers.<BookItem>lambdaQuery().eq(BookItem::getIsbn, isbn))
            .stream()
            .map(item -> new BookItemResponse(
                item.getItemId(),
                item.getIsbn(),
                item.getStatus(),
                item.getVersion()
            ))
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public BookInfo update(String isbn, BookUpdateRequest request) {
        BookInfo book = getByIsbn(isbn);
        BeanUtils.copyProperties(request, book);
        book.setIsbn(isbn);
        bookInfoMapper.updateById(book);
        return book;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(String isbn) {
        BookInfo book = getByIsbn(isbn);
        Long borrowedCount = bookItemMapper.selectCount(
            Wrappers.<BookItem>lambdaQuery()
                .eq(BookItem::getIsbn, isbn)
                .eq(BookItem::getStatus, BookItemStatus.BORROWED.getCode())
        );
        if (borrowedCount > 0) {
            throw new BusinessException("BOOK_HAS_BORROWED_ITEMS", "存在已借出的物理书，无法删除");
        }

        bookItemMapper.delete(Wrappers.<BookItem>lambdaQuery().eq(BookItem::getIsbn, isbn));
        bookInfoMapper.deleteById(book.getIsbn());
    }

    private BookStockResponse toStockResponse(BookInfo book) {
        int available = countByStatus(book.getIsbn(), BookItemStatus.AVAILABLE.getCode());
        int borrowed = countByStatus(book.getIsbn(), BookItemStatus.BORROWED.getCode());
        int maintenance = countByStatus(book.getIsbn(), BookItemStatus.MAINTENANCE.getCode());
        int lost = countByStatus(book.getIsbn(), BookItemStatus.LOST.getCode());
        return new BookStockResponse(
            book.getIsbn(),
            book.getTitle(),
            book.getAuthor(),
            book.getPublisher(),
            book.getCoverUrl(),
            book.getTotalStock(),
            available,
            borrowed,
            maintenance,
            lost
        );
    }

    private int countByStatus(String isbn, int status) {
        return Math.toIntExact(bookItemMapper.selectCount(
            Wrappers.<BookItem>lambdaQuery()
                .eq(BookItem::getIsbn, isbn)
                .eq(BookItem::getStatus, status)
        ));
    }
}
