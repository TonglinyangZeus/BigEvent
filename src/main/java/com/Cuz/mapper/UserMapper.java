package com.Cuz.mapper;

import com.Cuz.pojo.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
    // 根据用户名查找 用户
    @Select("select * from user where username=#{username}")
    User findByUserName(String username);

    // 将新用户添加到数据库中
    @Insert("insert into user(username, password, create_time, update_time)" +
            " values (#{username}, #{md5String}, now(), now())")
    void add(String username, String md5String);
    // 修改用户信息
    @Update("update user set nickname=#{nickname}, email=#{email}, update_time=#{updateTime} where id = #{id}")
    void update(User user);
    // 修改用户头像
    @Update("update user set user_pic= #{avatar}, update_time=now() where id = #{id}")
    void updateAvatar(String avatar, Integer id);

    @Update("update user set password= #{md5String}, update_time=now() where id = #{id}")
    void updatePwd(String md5String, Integer id);
}
