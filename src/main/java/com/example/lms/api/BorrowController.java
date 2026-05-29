package com.example.lms.api;

import com.example.lms.api.dto.BorrowBookRequest;
import com.example.lms.api.dto.BorrowRecordResponse;
import com.example.lms.domain.entity.BorrowRecord;
import com.example.lms.service.BorrowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/borrow-records")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    public Result<BorrowRecord> borrow(@Valid @RequestBody BorrowBookRequest request) {
        return Result.success(borrowService.borrowBook(request.getUserId(), request.getIsbn()));
    }

    @GetMapping
    public Result<List<BorrowRecordResponse>> list(@RequestParam(required = false) Long userId) {
        return Result.success(borrowService.listRecords(userId));
    }

    @PostMapping("/{recordId}/return")
    public Result<BorrowRecord> returnBook(@PathVariable Long recordId) {
        return Result.success(borrowService.returnBook(recordId));
    }
}
