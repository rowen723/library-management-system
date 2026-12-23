package com.itheima.service;

import com.itheima.mapper.BookMapper;
import com.itheima.mapper.BorrowMapper;
import com.itheima.mapper.UserMapper;
import com.itheima.pojo.BorrowRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BorrowService {
    @Autowired
    private BorrowMapper borrowMapper;
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private UserMapper userMapper;

    @Value("${app.max-books}")
    private int maxBooks = 5;

    // 扣库存和保存借阅记录必须一起成功，出错时一起回滚。
    @Transactional
    public Integer borrow(Integer userId, Integer bookId) {
        // 先锁住用户，避免同一个人同时借书时绕过借阅上限。
        if (userMapper.lockUserById(userId) == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        // 再锁住图书，避免多人同时借最后一本书。
        if (bookMapper.lockBookById(bookId) == null) {
            throw new IllegalArgumentException("图书不存在");
        }

        if (borrowMapper.countUnreturned(userId, bookId) > 0) {
            throw new IllegalArgumentException("这本书你还没还，不能重复借阅");
        }
        if (borrowMapper.countBorrowed(userId) >= maxBooks) {
            throw new IllegalArgumentException("最多同时借 " + maxBooks + " 本书，请先还书");
        }

        // 库存大于 0 才能减 1
        if (bookMapper.decreaseStock(bookId) == 0) {
            throw new IllegalArgumentException("这本书已借完");
        }
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        if (borrowMapper.insert(record) == 0) {
            throw new IllegalStateException("借阅记录保存失败");
        }
        return record.getId();
    }

    // 更新借阅状态和恢复库存必须一起成功。
    @Transactional
    public void returnBook(Integer userId, Integer recordId) {
        BorrowRecord record = borrowMapper.findByIdAndUserId(recordId, userId);
        if (record == null) {
            throw new IllegalArgumentException("找不到你的这条借阅记录");
        }
        if (record.getStatus() == 1) {
            throw new IllegalArgumentException("这本书已经还过了");
        }

        Integer bookId = record.getBookId();
        bookMapper.lockBookById(bookId);
        // 如果两次请求同时到达，只有第一次能把状态从 0 改成 1
        if (borrowMapper.markReturned(recordId, userId) == 0) {
            throw new IllegalArgumentException("请勿重复还书");
        }
        if (bookMapper.increaseStock(bookId) == 0) {
            throw new IllegalStateException("库存恢复失败");
        }
    }

    public List<BorrowRecord> findMyRecords(Integer userId) {
        return borrowMapper.findByUserId(userId);
    }
}
