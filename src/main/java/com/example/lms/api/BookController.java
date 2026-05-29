package com.example.lms.api;

import com.example.lms.api.dto.BookCreateRequest;
import com.example.lms.api.dto.BookItemResponse;
import com.example.lms.api.dto.BookStockResponse;
import com.example.lms.api.dto.BookUpdateRequest;
import com.example.lms.domain.entity.BookInfo;
import com.example.lms.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PostMapping
    public Result<BookInfo> create(@Valid @RequestBody BookCreateRequest request) {
        return Result.success(bookService.create(request));
    }

    @GetMapping("/{isbn}")
    public Result<BookInfo> getByIsbn(@PathVariable String isbn) {
        return Result.success(bookService.getByIsbn(isbn));
    }

    @GetMapping
    public Result<List<BookStockResponse>> list() {
        return Result.success(bookService.listWithStock());
    }

    @GetMapping("/{isbn}/items")
    public Result<List<BookItemResponse>> listItems(@PathVariable String isbn) {
        return Result.success(bookService.listItems(isbn));
    }

    @PutMapping("/{isbn}")
    public Result<BookInfo> update(@PathVariable String isbn, @Valid @RequestBody BookUpdateRequest request) {
        return Result.success(bookService.update(isbn, request));
    }

    @DeleteMapping("/{isbn}")
    public Result<Void> delete(@PathVariable String isbn) {
        bookService.delete(isbn);
        return Result.success(null);
    }
}
