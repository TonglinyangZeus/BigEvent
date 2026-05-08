package com.Cuz.mapper;

import com.Cuz.pojo.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    // 根据用户名查找 用户
    @Select("select * from user where username=#{username}")
    User findByUserName(String username);

    // 将新用户添加到数据库中
    @Insert("insert into user(username, password, create_time, update_time)" +
            " values (#{username}, #{md5String}, now(), now())")
    void add(String username, String md5String);
}
