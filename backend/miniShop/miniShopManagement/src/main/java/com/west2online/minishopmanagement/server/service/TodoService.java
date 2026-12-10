package com.west2online.minishopmanagement.server.service;

import com.west2online.minishopmanagement.pojo.dto.TodoDTO;

public interface TodoService {

    void add(TodoDTO todoDTO);

    void deleteById(Long id);

    void update(TodoDTO todoDTO);

    void finishedOrUnfinished(Integer status, Long id);
}
