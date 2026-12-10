package com.west2online.minishopmanagement.server.service;

import com.west2online.minishopmanagement.common.result.PageResult;
import com.west2online.minishopmanagement.pojo.dto.TodoDTO;
import com.west2online.minishopmanagement.pojo.dto.TodoPageQueryDTO;
import com.west2online.minishopmanagement.pojo.entity.Todo;

public interface TodoService {

    void add(TodoDTO todoDTO);

    void deleteById(Long id);

    void update(TodoDTO todoDTO);

    void finishedOrUnfinished(Integer status, Long id);

    PageResult pageQuery(TodoPageQueryDTO todoPageQueryDTO);

    Todo getById(Long id);
}
