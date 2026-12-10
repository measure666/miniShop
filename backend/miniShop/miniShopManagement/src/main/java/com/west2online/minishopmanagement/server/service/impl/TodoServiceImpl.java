package com.west2online.minishopmanagement.server.service.impl;

import com.west2online.minishopmanagement.common.constant.StatusConstant;
import com.west2online.minishopmanagement.pojo.dto.TodoDTO;
import com.west2online.minishopmanagement.pojo.entity.Todo;
import com.west2online.minishopmanagement.server.mapper.TodoMapper;
import com.west2online.minishopmanagement.server.service.TodoService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TodoServiceImpl implements TodoService {

    @Autowired
    private TodoMapper todoMapper;

    @Override
    public void add(TodoDTO todoDTO) {
        Todo todo = new Todo();
        BeanUtils.copyProperties(todoDTO, todo);

        todo.setStatus(StatusConstant.UNFINISHED);
        todo.setCreateTime(LocalDateTime.now());
        todo.setUpdateTime(LocalDateTime.now());

        todoMapper.insert(todo);
    }

    @Override
    public void deleteById(Long id) {
        todoMapper.deleteById(id);
    }

    @Override
    public void update(TodoDTO todoDTO) {
        Todo todo = new Todo();
        BeanUtils.copyProperties(todoDTO, todo);

        todo.setUpdateTime(LocalDateTime.now());

        todoMapper.update(todo);
    }

    @Override
    public void finishedOrUnfinished(Integer status, Long id) {
        Todo todo = Todo.builder().id(id).status(status).updateTime(LocalDateTime.now()).build();

        todoMapper.update(todo);
    }
}
