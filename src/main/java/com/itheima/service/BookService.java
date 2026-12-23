package com.itheima.service;

import com.itheima.mapper.BookMapper;
import com.itheima.mapper.BorrowMapper;
import com.itheima.pojo.Book;
import com.itheima.pojo.CategoryCount;
import com.itheima.pojo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BookService {
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private BorrowMapper borrowMapper;

    public List<Book> findAll() {
        return bookMapper.findAll();
    }

    public Book findById(Integer id) {
        Book book = bookMapper.findById(id);
        if (book == null) {
            throw new IllegalArgumentException("图书不存在");
        }
        return book;
    }

    public PageResult<Book> findPage(Integer page, Integer pageSize, String keyword, String category) {
        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException("页码从1开始，每页可查1到100条");
        }
        // 计算分页起点；超出 int 范围时不再执行查询。
        long offset = (long) (page - 1) * pageSize;
        if (offset > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("页码过大");
        }
        if (keyword != null) {
            keyword = keyword.trim();
        }
        if (category != null) {
            category = category.trim();
        }
        long total = bookMapper.countBooks(keyword, category);
        List<Book> rows = bookMapper.findPage(keyword, category, (int) offset, pageSize);
        return new PageResult<>(total, rows);
    }

    public List<CategoryCount> countByCategory() {
        return bookMapper.countByCategory();
    }

    public Integer insert(Book book) {
        checkBook(book);
        bookMapper.insert(book);
        return book.getId();
    }

    public void update(Book book) {
        checkBook(book);
        if (bookMapper.update(book) == 0) {
            throw new IllegalArgumentException("图书不存在");
        }
    }

    public void updateStock(Integer id, Integer stock) {
        checkStock(stock);
        if (bookMapper.updateStock(id, stock) == 0) {
            throw new IllegalArgumentException("图书不存在");
        }
    }

    @Transactional
    public void deleteById(Integer id) {
        if (bookMapper.lockBookById(id) == null) {
            throw new IllegalArgumentException("图书不存在");
        }
        if (borrowMapper.countByBookId(id) > 0) {
            throw new IllegalArgumentException("还有人没还这本书，暂时不能删除");
        }
        bookMapper.deleteById(id);
    }

    private void checkBook(Book book) {
        book.setName(checkText(book.getName(), "书名", 100));
        book.setAuthor(checkText(book.getAuthor(), "作者", 60));
        book.setCategory(checkText(book.getCategory(), "分类", 30));
        checkStock(book.getStock());
    }

    private String checkText(String text, String field, int maxLength) {
        if (text == null || text.isBlank() || text.trim().length() > maxLength) {
            throw new IllegalArgumentException(field + "不能为空，最多" + maxLength + "个字符");
        }
        return text.trim();
    }

    private void checkStock(Integer stock) {
        if (stock == null || stock < 0 || stock > 100000) {
            throw new IllegalArgumentException("库存应在0到100000之间");
        }
    }
}
