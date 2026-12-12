package com.west2online.minishopmanagement.server.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.west2online.minishopmanagement.common.constant.StatusConstant;
import com.west2online.minishopmanagement.common.exception.TodoNotFoundException;
import com.west2online.minishopmanagement.common.result.PageResult;
import com.west2online.minishopmanagement.pojo.dto.TodoDTO;
import com.west2online.minishopmanagement.pojo.dto.TodoPageQueryDTO;
import com.west2online.minishopmanagement.pojo.entity.Todo;
import com.west2online.minishopmanagement.server.mapper.TodoMapper;
import com.west2online.minishopmanagement.server.service.TodoService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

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
        int rows = todoMapper.deleteById(id);

        if(rows == 0){
            throw new TodoNotFoundException("待办不存在");
        }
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

    @Override
    public PageResult pageQuery(TodoPageQueryDTO todoPageQueryDTO) {
        PageHelper.startPage(todoPageQueryDTO.getPage(), todoPageQueryDTO.getPageSize());

        Page<Todo> page = todoMapper.pageQuery(todoPageQueryDTO);

        long total = page.getTotal();
        List<Todo> records = page.getResult();
        return new PageResult(total, records);
    }

    @Override
    public Todo getById(Long id) {
        Todo todo = todoMapper.getById(id);
        return todo;
    }
}
