package com.itheima.mapper;

import com.itheima.pojo.Book;
import com.itheima.pojo.CategoryCount;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface BookMapper {
    @Select("select id, name, author, category, stock from book where deleted = 0 order by id asc")
    List<Book> findAll();

    @Select("select id, name, author, category, stock from book where id = #{id} and deleted = 0")
    Book findById(Integer id);

    @Insert("""
            insert into book(name, author, category, stock)
            values (#{name}, #{author}, #{category}, #{stock})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Book book);

    @Update("""
            update book set name = #{name}, author = #{author},
                category = #{category}, stock = #{stock}
            where id = #{id} and deleted = 0
            """)
    int update(Book book);

    @Update("update book set stock = #{stock} where id = #{id} and deleted = 0")
    int updateStock(@Param("id") Integer id, @Param("stock") Integer stock);

    // 只从书目里下架，借阅记录里还要显示书名
    @Update("update book set deleted = 1 where id = #{id} and deleted = 0")
    int deleteById(Integer id);

    @Select("select id from book where id = #{id} and deleted = 0 for update")
    Integer lockBookById(Integer id);

    @Update("update book set stock = stock - 1 where id = #{id} and stock > 0")
    int decreaseStock(Integer id);

    @Update("update book set stock = stock + 1 where id = #{id}")
    int increaseStock(Integer id);

    // 两条查询共用相同的条件，否则翻页时总数可能不对
    String FILTER = """
            from book where deleted = 0
            <if test="keyword != null and keyword != ''">
                and (name like concat('%', #{keyword}, '%')
                     or author like concat('%', #{keyword}, '%'))
            </if>
            <if test="category != null and category != ''">
                and category = #{category}
            </if>
            """;

    @Select("<script>select id, name, author, category, stock " + FILTER
            + " order by id asc limit #{offset}, #{pageSize}</script>")
    List<Book> findPage(@Param("keyword") String keyword, @Param("category") String category,
                        @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    @Select("<script>select count(*) " + FILTER + "</script>")
    long countBooks(@Param("keyword") String keyword, @Param("category") String category);

    @Select("""
            select category, count(*) as count from book
            where deleted = 0 group by category order by count desc, category
            """)
    List<CategoryCount> countByCategory();
}
