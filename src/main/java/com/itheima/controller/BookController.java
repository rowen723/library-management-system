package com.itheima.controller;

import com.itheima.common.Result;
import com.itheima.pojo.Book;
import com.itheima.pojo.CategoryCount;
import com.itheima.pojo.PageResult;
import com.itheima.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {
    @Autowired
    private BookService bookService;

    @GetMapping
    public Result<PageResult<Book>> list(@RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String category) {
        return Result.success(bookService.findPage(page, pageSize, keyword, category));
    }

    @GetMapping("/all")
    public Result<List<Book>> all() {
        return Result.success(bookService.findAll());
    }

    @GetMapping("/categories")
    public Result<List<CategoryCount>> categories() {
        return Result.success(bookService.countByCategory());
    }

    @GetMapping("/{id}")
    public Result<Book> findById(@PathVariable Integer id) {
        return Result.success(bookService.findById(id));
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody Book book) {
        return Result.success(bookService.insert(book));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Integer id, @RequestBody Book book) {
        book.setId(id);
        bookService.update(book);
        return Result.success(null);
    }

    @PutMapping("/{id}/stock")
    public Result<Void> updateStock(@PathVariable Integer id, @RequestParam Integer stock) {
        bookService.updateStock(id, stock);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Integer id) {
        bookService.deleteById(id);
        return Result.success(null);
    }
}
