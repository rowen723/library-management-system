package com.itheima.mapper;

import com.itheima.pojo.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {
    @Select("select id, username, password, admin from sys_user where username = #{username}")
    User findByUsername(String username);

    // 注册时只保存用户名和密码，普通用户不能自己指定管理员身份
    @Insert("insert into sys_user(username, password) values(#{username}, #{password})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Select("select id, username, avatar, admin from sys_user where id = #{id}")
    User findById(Integer id);

    @Update("update sys_user set avatar = #{avatar} where id = #{id}")
    int updateAvatar(@Param("id") Integer id, @Param("avatar") String avatar);

    @Select("select id from sys_user where id = #{id} for update")
    Integer lockUserById(Integer id);
}
