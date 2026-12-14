package com.west2online.minishopmanagement.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInfoVO {
    private Long id;

    private String username;

    private String name;

    private String phone;

    private String sex;
}
