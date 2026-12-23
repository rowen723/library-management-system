package com.itheima;

import com.itheima.mapper.BookMapper;
import com.itheima.mapper.BorrowMapper;
import com.itheima.pojo.Book;
import com.itheima.pojo.CategoryCount;
import com.itheima.pojo.PageResult;
import com.itheima.service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {
    @Mock
    private BookMapper bookMapper;

    @Mock
    private BorrowMapper borrowMapper;

    @InjectMocks
    private BookService bookService;

    @Test
    void secondPage() {
        Book book = new Book(6, "Java核心技术", "霍斯特曼", "计算机", 2);
        when(bookMapper.countBooks("Java", "计算机")).thenReturn(4L);
        // 每页 3 本，第二页从第 4 本开始
        when(bookMapper.findPage("Java", "计算机", 3, 3)).thenReturn(List.of(book));

        PageResult<Book> result = bookService.findPage(2, 3, "Java", "计算机");
        assertEquals(4, result.getTotal());
        assertEquals(List.of(book), result.getRows());
    }

    @Test
    void invalidPage() {
        assertThrows(IllegalArgumentException.class, () -> bookService.findPage(0, 5, null, null));
        verifyNoInteractions(bookMapper);
    }

    @Test
    void addBook() {
        Book book = new Book(null, " 小王子 ", "圣埃克苏佩里", "文学", 1);
        bookService.insert(book);
        assertEquals("小王子", book.getName());
        verify(bookMapper).insert(book);
    }

    @Test
    void emptyBookName() {
        Book book = new Book(null, "  ", "余华", "文学", 1);
        assertThrows(IllegalArgumentException.class, () -> bookService.insert(book));
        verifyNoInteractions(bookMapper);
    }

    @Test
    void negativeStock() {
        assertThrows(IllegalArgumentException.class, () -> bookService.updateStock(2, -1));
        verifyNoInteractions(bookMapper);
    }

    @Test
    void findBookById() {
        Book book = new Book(1, "三体", "刘慈欣", "科幻", 3);
        when(bookMapper.findById(1)).thenReturn(book);

        assertEquals("三体", bookService.findById(1).getName());
    }

    @Test
    void missingBook() {
        when(bookMapper.findById(99)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> bookService.findById(99));
    }

    @Test
    void categoryStatistics() {
        CategoryCount count = new CategoryCount();
        count.setCategory("文学");
        count.setCount(4);
        List<CategoryCount> counts = List.of(count);
        when(bookMapper.countByCategory()).thenReturn(counts);

        assertEquals(counts, bookService.countByCategory());
    }

    @Test
    void updateBook() {
        Book book = new Book(1, "三体", "刘慈欣", "科幻", 3);
        when(bookMapper.update(book)).thenReturn(1);

        bookService.update(book);
        verify(bookMapper).update(book);
    }

    @Test
    void deleteBookWithoutActiveBorrow() {
        when(bookMapper.lockBookById(1)).thenReturn(1);
        when(borrowMapper.countByBookId(1)).thenReturn(0);
        when(bookMapper.deleteById(1)).thenReturn(1);

        bookService.deleteById(1);
        verify(bookMapper).deleteById(1);
    }

    @Test
    void cannotDeleteBookWithActiveBorrow() {
        when(bookMapper.lockBookById(1)).thenReturn(1);
        when(borrowMapper.countByBookId(1)).thenReturn(1);

        assertThrows(IllegalArgumentException.class, () -> bookService.deleteById(1));
        verify(bookMapper, never()).deleteById(1);
    }
}
