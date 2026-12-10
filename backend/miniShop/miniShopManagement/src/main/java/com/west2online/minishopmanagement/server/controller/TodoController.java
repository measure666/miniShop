package com.west2online.minishopmanagement.server.controller;

import com.west2online.minishopmanagement.common.result.Result;
import com.west2online.minishopmanagement.pojo.dto.TodoDTO;
import com.west2online.minishopmanagement.server.service.TodoService;
import jakarta.validation.Valid;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/todo")
public class TodoController {
    @Autowired
    private TodoService todoService;

    @PostMapping
    public Result add(@Valid @RequestBody TodoDTO todoDTO) {
        todoService.add(todoDTO);
        return Result.success();
    }

    @DeleteMapping
    public Result deleteById(@RequestParam Long id) {
        todoService.deleteById(id);
        return Result.success();
    }

    @PutMapping
    public Result update(@Valid @RequestBody TodoDTO todoDTO) {
        todoService.update(todoDTO);
        return Result.success();
    }

    @PutMapping("/status/{status}")
    public Result finishedOrUnfinished(@PathVariable("status") Integer status,@RequestParam Long id) {
        todoService.finishedOrUnfinished(status, id);
        return Result.success();
    }

}
