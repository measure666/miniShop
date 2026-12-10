package com.west2online.minishopmanagement.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class user {
    private Long id;

    private String username;

    private String name;

    private String password;

    private String phone;

    private String sex;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
