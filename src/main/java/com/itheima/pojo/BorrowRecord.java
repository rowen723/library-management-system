package com.itheima.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BorrowRecord {
    private Integer id;
    private Integer userId;
    private Integer bookId;
    private String bookName;
    private LocalDateTime borrowTime;
    private LocalDateTime returnTime;
    private Integer status;  // 0 未还，1 已还
    private boolean overdue;
}
