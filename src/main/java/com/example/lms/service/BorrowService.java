package com.example.lms.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.lms.api.dto.BorrowRecordResponse;
import com.example.lms.domain.entity.BookInfo;
import com.example.lms.domain.entity.BookItem;
import com.example.lms.domain.entity.BorrowRecord;
import com.example.lms.domain.entity.User;
import com.example.lms.domain.enums.BorrowRecordStatus;
import com.example.lms.exception.BookOutOfStockException;
import com.example.lms.exception.BusinessException;
import com.example.lms.mapper.BookInfoMapper;
import com.example.lms.mapper.BookItemMapper;
import com.example.lms.mapper.BorrowRecordMapper;
import com.example.lms.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowService {

    private static final int MIN_CREDIT_SCORE = 60;
    private static final int MAX_BORROWING_COUNT = 5;
    private static final int BORROW_DAYS = 30;
    private static final int MAX_RETRY = 3;

    private final UserMapper userMapper;
    private final BookInfoMapper bookInfoMapper;
    private final BookItemMapper bookItemMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public BorrowRecord borrowBook(Long userId, String isbn) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("USER_NOT_FOUND", "用户不存在");
        }
        if (user.getCreditScore() < MIN_CREDIT_SCORE) {
            throw new BusinessException("LOW_CREDIT_SCORE", "信用分低于60，禁止借阅");
        }

        Long borrowingCount = borrowRecordMapper.selectCount(
            Wrappers.<BorrowRecord>lambdaQuery()
                .eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getStatus, BorrowRecordStatus.BORROWING.getCode())
        );
        if (borrowingCount >= MAX_BORROWING_COUNT) {
            throw new BusinessException("BORROW_LIMIT_EXCEEDED", "当前借阅数量已达上限5本");
        }

        BookInfo bookInfo = bookInfoMapper.selectById(isbn);
        if (bookInfo == null) {
            throw new BusinessException("BOOK_NOT_FOUND", "图书不存在");
        }

        if (bookItemMapper.countAvailableStock(isbn) <= 0) {
            throw new BookOutOfStockException("当前图书暂无可借库存");
        }

        for (int retry = 0; retry < MAX_RETRY; retry++) {
            BookItem item = bookItemMapper.selectOneAvailableItem(isbn);
            if (item == null) {
                throw new BookOutOfStockException("当前图书暂无可借库存");
            }

            int updated = bookItemMapper.borrowByOptimisticLock(item.getItemId(), item.getVersion());
            if (updated == 1) {
                LocalDateTime now = LocalDateTime.now();

                BorrowRecord record = new BorrowRecord();
                record.setUserId(userId);
                record.setItemId(item.getItemId());
                record.setBorrowTime(now);
                record.setDueTime(now.plusDays(BORROW_DAYS));
                record.setStatus(BorrowRecordStatus.BORROWING.getCode());

                borrowRecordMapper.insert(record);
                return record;
            }
        }

        throw new BusinessException("CONCURRENT_BORROW_CONFLICT", "当前图书借阅竞争激烈，请稍后重试");
    }

    public List<BorrowRecordResponse> listRecords(Long userId) {
        return borrowRecordMapper.selectList(
                Wrappers.<BorrowRecord>lambdaQuery()
                    .eq(userId != null, BorrowRecord::getUserId, userId)
                    .orderByDesc(BorrowRecord::getBorrowTime)
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public BorrowRecord returnBook(Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("BORROW_RECORD_NOT_FOUND", "借阅记录不存在");
        }
        if (!Integer.valueOf(BorrowRecordStatus.BORROWING.getCode()).equals(record.getStatus())) {
            throw new BusinessException("BORROW_RECORD_CLOSED", "该借阅记录已关闭，不能重复归还");
        }

        BookItem item = bookItemMapper.selectById(record.getItemId());
        if (item == null) {
            throw new BusinessException("BOOK_ITEM_NOT_FOUND", "物理书不存在");
        }

        int updated = bookItemMapper.returnByOptimisticLock(item.getItemId(), item.getVersion());
        if (updated != 1) {
            throw new BusinessException("RETURN_CONFLICT", "图书状态已变化，请刷新后重试");
        }

        record.setReturnTime(LocalDateTime.now());
        record.setStatus(BorrowRecordStatus.RETURNED.getCode());
        borrowRecordMapper.updateById(record);
        return record;
    }

    private BorrowRecordResponse toResponse(BorrowRecord record) {
        User user = userMapper.selectById(record.getUserId());
        BookItem item = bookItemMapper.selectById(record.getItemId());
        BookInfo book = item == null ? null : bookInfoMapper.selectById(item.getIsbn());
        return new BorrowRecordResponse(
            record.getRecordId(),
            record.getUserId(),
            user == null ? null : user.getUsername(),
            record.getItemId(),
            item == null ? null : item.getIsbn(),
            book == null ? null : book.getTitle(),
            record.getBorrowTime(),
            record.getDueTime(),
            record.getReturnTime(),
            record.getStatus()
        );
    }
}
