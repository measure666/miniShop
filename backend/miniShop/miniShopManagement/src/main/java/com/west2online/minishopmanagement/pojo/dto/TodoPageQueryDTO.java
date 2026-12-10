package com.west2online.minishopmanagement.pojo.dto;

import lombok.Data;

@Data
public class TodoPageQueryDTO {
    private int page;

    private int pageSize;

    private String title;

    private String content;
}
