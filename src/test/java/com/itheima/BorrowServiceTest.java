package com.itheima;

import com.itheima.mapper.BookMapper;
import com.itheima.mapper.BorrowMapper;
import com.itheima.mapper.UserMapper;
import com.itheima.pojo.BorrowRecord;
import com.itheima.service.BorrowService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowServiceTest {
    @Mock
    private UserMapper userMapper;
    @Mock
    private BookMapper bookMapper;
    @Mock
    private BorrowMapper borrowMapper;
    @InjectMocks
    private BorrowService borrowService;

    // 模拟 1 号读者借 2 号书
    private void prepareBorrow() {
        when(userMapper.lockUserById(1)).thenReturn(1);
        when(bookMapper.lockBookById(2)).thenReturn(2);
    }

    @Test
    void borrowBook() {
        prepareBorrow();
        when(bookMapper.decreaseStock(2)).thenReturn(1);
        when(borrowMapper.insert(any(BorrowRecord.class))).thenReturn(1);

        borrowService.borrow(1, 2);
        verify(bookMapper).decreaseStock(2);
        verify(borrowMapper).insert(any(BorrowRecord.class));
    }

    @Test
    void borrowSameBookTwice() {
        prepareBorrow();
        when(borrowMapper.countUnreturned(1, 2)).thenReturn(1);

        assertThrows(IllegalArgumentException.class, () -> borrowService.borrow(1, 2));
        verify(bookMapper, never()).decreaseStock(2);
    }

    @Test
    void reachBorrowLimit() {
        prepareBorrow();
        when(borrowMapper.countBorrowed(1)).thenReturn(5);

        assertThrows(IllegalArgumentException.class, () -> borrowService.borrow(1, 2));
        verify(bookMapper, never()).decreaseStock(2);
    }

    @Test
    void outOfStock() {
        prepareBorrow();
        when(bookMapper.decreaseStock(2)).thenReturn(0);

        assertThrows(IllegalArgumentException.class, () -> borrowService.borrow(1, 2));
        verify(borrowMapper, never()).insert(any(BorrowRecord.class));
    }

    @Test
    void returnBook() {
        // 归还时传记录编号 9，恢复库存时用图书编号 2
        BorrowRecord record = new BorrowRecord();
        record.setBookId(2);
        record.setStatus(0);
        when(borrowMapper.findByIdAndUserId(9, 1)).thenReturn(record);
        when(bookMapper.lockBookById(2)).thenReturn(2);
        when(borrowMapper.markReturned(9, 1)).thenReturn(1);
        when(bookMapper.increaseStock(2)).thenReturn(1);

        borrowService.returnBook(1, 9);
        verify(borrowMapper).markReturned(9, 1);
        verify(bookMapper).increaseStock(2);
    }

    @Test
    void alreadyReturned() {
        BorrowRecord record = new BorrowRecord();
        record.setBookId(2);
        record.setStatus(1);
        when(borrowMapper.findByIdAndUserId(9, 1)).thenReturn(record);

        assertThrows(IllegalArgumentException.class, () -> borrowService.returnBook(1, 9));
        verify(bookMapper, never()).increaseStock(2);
    }

    @Test
    void cannotReturnSomeoneElsesBook() {
        when(borrowMapper.findByIdAndUserId(9, 3)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> borrowService.returnBook(3, 9));
        verify(borrowMapper, never()).markReturned(9, 3);
        verify(bookMapper, never()).increaseStock(anyInt());
    }

    @Test
    void userNotFound() {
        when(userMapper.lockUserById(1)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> borrowService.borrow(1, 2));
        verifyNoInteractions(bookMapper, borrowMapper);
    }

    @Test
    void bookNotFound() {
        when(userMapper.lockUserById(1)).thenReturn(1);
        when(bookMapper.lockBookById(2)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> borrowService.borrow(1, 2));
        verifyNoInteractions(borrowMapper);
    }

    @Test
    void borrowRecordSaveFailure() {
        prepareBorrow();
        when(bookMapper.decreaseStock(2)).thenReturn(1);
        when(borrowMapper.insert(any(BorrowRecord.class))).thenReturn(0);

        assertThrows(IllegalStateException.class, () -> borrowService.borrow(1, 2));
    }

    @Test
    void returnRecordNotFound() {
        when(borrowMapper.findByIdAndUserId(9, 1)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> borrowService.returnBook(1, 9));
        verify(bookMapper, never()).increaseStock(anyInt());
    }
}
