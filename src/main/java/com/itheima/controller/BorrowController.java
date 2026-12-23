package com.itheima.controller;

import com.itheima.common.Result;
import com.itheima.pojo.BorrowRecord;
import com.itheima.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/borrow")
public class BorrowController {
    @Autowired
    private BorrowService borrowService;

    @PostMapping("/{bookId}")
    public Result<Integer> borrow(@RequestAttribute("userId") Integer userId,
                                  @PathVariable Integer bookId) {
        return Result.success(borrowService.borrow(userId, bookId));
    }

    @PutMapping("/{recordId}/return")
    public Result<Void> returnBook(@RequestAttribute("userId") Integer userId,
                                   @PathVariable Integer recordId) {
        borrowService.returnBook(userId, recordId);
        return Result.success(null);
    }

    @GetMapping("/records")
    public Result<List<BorrowRecord>> findMyRecords(@RequestAttribute("userId") Integer userId) {
        return Result.success(borrowService.findMyRecords(userId));
    }
}
