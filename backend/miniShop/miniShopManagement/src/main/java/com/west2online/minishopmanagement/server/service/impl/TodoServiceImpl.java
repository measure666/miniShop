package com.west2online.minishopmanagement.server.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.west2online.minishopmanagement.common.constant.StatusConstant;
import com.west2online.minishopmanagement.common.constant.TodoConstant;
import com.west2online.minishopmanagement.common.context.BaseContext;
import com.west2online.minishopmanagement.common.exception.BaseException;
import com.west2online.minishopmanagement.common.exception.TodoException;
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

    /**
     * 新增待办
     * @param todoDTO
     * @return
     */
    @Override
    public void add(TodoDTO todoDTO) {
        Todo todo = new Todo();
        BeanUtils.copyProperties(todoDTO, todo);

        todo.setUserId(BaseContext.getCurrentId());
        todo.setStatus(StatusConstant.UNFINISHED);
        todo.setCreateTime(LocalDateTime.now());
        todo.setUpdateTime(LocalDateTime.now());

        todoMapper.insert(todo);
    }

    /**
     * 删除待办
     * @param id
     * @return
     */
    @Override
    public void deleteById(Long id) {
        Long userId = BaseContext.getCurrentId();

        int rows = todoMapper.deleteById(id,userId);

        if(rows == 0){
            throw new TodoException(TodoConstant.DELETED_ERROR);
        }
    }

    /**
     * 更新待办
     * @param todoDTO
     * @return
     */
    @Override
    public void update(TodoDTO todoDTO) {
        Todo todo = new Todo();
        BeanUtils.copyProperties(todoDTO, todo);

        todo.setUserId(BaseContext.getCurrentId());
        todo.setUpdateTime(LocalDateTime.now());

        int rows = todoMapper.update(todo);

        if(rows == 0){
            throw new TodoException(TodoConstant.UPDATE_ERROR);
        }
    }

    /**
     * 更新待办的状态
     * @param status
     * @param id
     * @return
     */
    @Override
    public void finishedOrUnfinished(Integer status, Long id) {
        if(!status.equals(StatusConstant.UNFINISHED)  && !status.equals(StatusConstant.FINISHED)){
            throw new BaseException(TodoConstant.INVALID_STATUS);
        }
        Todo todo = Todo.builder().id(id).status(status).updateTime(LocalDateTime.now()).userId(BaseContext.getCurrentId()).build();

        int rows = todoMapper.update(todo);

        if(rows == 0){
            throw new TodoException(TodoConstant.UPDATE_ERROR);
        }
    }

    /**
     * 分页查询
     * @param todoPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(TodoPageQueryDTO todoPageQueryDTO) {
        todoPageQueryDTO.setUserId(BaseContext.getCurrentId());

        PageHelper.startPage(todoPageQueryDTO.getPage(), todoPageQueryDTO.getPageSize());

        Page<Todo> page = todoMapper.pageQuery(todoPageQueryDTO);

        long total = page.getTotal();
        List<Todo> records = page.getResult();
        return new PageResult(total, records);
    }

    /**
     * 单条查询
     * @param id
     * @return
     */
    @Override
    public Todo getById(Long id) {
        Long userId = BaseContext.getCurrentId();

        Todo todo = todoMapper.getById(id,userId);

        if(todo == null){
            throw new TodoException(TodoConstant.TODO_NOT_FOUND);
        }
        return todo;
    }
}
