package com.itheima.mapper;

import com.itheima.pojo.BorrowRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface BorrowMapper {
    @Select("""
            select count(*) from borrow_record
            where user_id = #{userId} and book_id = #{bookId} and status = 0
            """)
    int countUnreturned(@Param("userId") Integer userId, @Param("bookId") Integer bookId);

    @Select("select count(*) from borrow_record where user_id = #{userId} and status = 0")
    int countBorrowed(Integer userId);

    @Select("select count(*) from borrow_record where book_id = #{bookId} and status = 0")
    int countByBookId(Integer bookId);

    @Insert("""
            insert into borrow_record(user_id, book_id, borrow_time, status)
            values(#{userId}, #{bookId}, now(), 0)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BorrowRecord record);

    // 超期只在查记录时判断，不需要每天改一次数据库
    @Select("""
            select r.id, r.user_id, r.book_id, b.name as book_name,
                   r.borrow_time, r.return_time, r.status,
                   (r.status = 0 and now() > date_add(r.borrow_time, interval 30 day)) as overdue
            from borrow_record r join book b on r.book_id = b.id
            where r.user_id = #{userId}
            order by r.id desc
            """)
    List<BorrowRecord> findByUserId(Integer userId);

    @Select("""
            select id, book_id, status from borrow_record
            where id = #{id} and user_id = #{userId}
            """)
    BorrowRecord findByIdAndUserId(@Param("id") Integer id, @Param("userId") Integer userId);

    @Update("""
            update borrow_record set status = 1, return_time = now()
            where id = #{id} and user_id = #{userId} and status = 0
            """)
    int markReturned(@Param("id") Integer id, @Param("userId") Integer userId);
}
