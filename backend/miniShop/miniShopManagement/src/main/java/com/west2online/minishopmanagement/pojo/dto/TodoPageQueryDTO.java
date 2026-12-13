package com.west2online.minishopmanagement.pojo.dto;

import lombok.Data;

@Data
public class TodoPageQueryDTO {
    private Long userId;

    private int page;

    private int pageSize;

    private String title;

    private String content;
}
