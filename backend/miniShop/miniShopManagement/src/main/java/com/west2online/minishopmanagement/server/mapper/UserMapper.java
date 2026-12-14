package com.west2online.minishopmanagement.server.mapper;

import com.west2online.minishopmanagement.pojo.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    /**
     * 根据用户名称查询用户
     * @param username
     * @return
     */
    @Select("select * from user where username = #{username}")
    User getByUsername(String username);

    /**
     * 插入用户
     * @param user
     * @return
     */
    @Insert("insert into user (name, username, password, phone, sex, create_time, update_time) " +
            "VALUES " +
            "(#{name},#{username},#{password},#{phone},#{sex},#{createTime},#{updateTime})")
    int insert(User user);

    /**
     * 查询用户
     * @param id
     * @return
     */
    @Select("select * from user where id = #{id}")
    User getById(Long id);

    /**
     * 更新用户
     * @param user
     * @return
     */
    int update(User user);
}
