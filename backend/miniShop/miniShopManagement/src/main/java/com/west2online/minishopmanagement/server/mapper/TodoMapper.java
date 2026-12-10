package com.west2online.minishopmanagement.server.mapper;

import com.github.pagehelper.Page;
import com.west2online.minishopmanagement.pojo.dto.TodoPageQueryDTO;
import com.west2online.minishopmanagement.pojo.entity.Todo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TodoMapper {
    @Insert("insert into todo(user_id, title, content, status, create_time, update_time) " +
            "VALUES (#{userId},#{title},#{content},#{status},#{createTime},#{updateTime})")
    void insert(Todo todo);

    @Delete("delete from todo where id = #{id}")
    void deleteById(Long id);

    void update(Todo todo);

    Page<Todo> pageQuery(TodoPageQueryDTO todoPageQueryDTO);

    @Select("select * from todo where id = #{id}")
    Todo getById(Long id);
}
