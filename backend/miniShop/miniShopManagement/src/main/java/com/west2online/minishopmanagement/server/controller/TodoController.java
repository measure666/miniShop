package com.west2online.minishopmanagement.server.controller;

import com.github.pagehelper.Page;
import com.west2online.minishopmanagement.common.result.PageResult;
import com.west2online.minishopmanagement.common.result.Result;
import com.west2online.minishopmanagement.pojo.dto.TodoDTO;
import com.west2online.minishopmanagement.pojo.dto.TodoPageQueryDTO;
import com.west2online.minishopmanagement.pojo.entity.Todo;
import com.west2online.minishopmanagement.server.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/todo")
public class TodoController {
    @Autowired
    private TodoService todoService;

    /**
     * 新增待办
     * @param todoDTO
     * @return
     */
    @PostMapping
    public Result add(@Valid @RequestBody TodoDTO todoDTO) {
        todoService.add(todoDTO);
        return Result.success();
    }

    /**
     * 删除待办
     * @param id
     * @return
     */
    @DeleteMapping
    public Result deleteById(@RequestParam Long id) {
        todoService.deleteById(id);
        return Result.success();
    }

    /**
     * 更新待办
     * @param todoDTO
     * @return
     */
    @PutMapping
    public Result update(@Valid @RequestBody TodoDTO todoDTO) {
        todoService.update(todoDTO);
        return Result.success();
    }

    /**
     * 更新待办的状态
     * @param status
     * @param id
     * @return
     */
    @PutMapping("/status/{status}")
    public Result finishedOrUnfinished(@PathVariable("status") Integer status,@RequestParam Long id) {
        todoService.finishedOrUnfinished(status, id);
        return Result.success();
    }

    /**
     * 分页查询
     * @param todoPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    public Result<PageResult> page(TodoPageQueryDTO todoPageQueryDTO){
        PageResult pageResult = todoService.pageQuery(todoPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 单条查询
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public Result<Todo> getById(@PathVariable Long id){
        Todo todo = todoService.getById(id);
        return Result.success(todo);
    }
}
