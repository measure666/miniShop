package com.west2online.minishopmanagement.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPasswordDTO {
    @NotBlank(message = "原密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度应为6到32个字符")
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度应为6到32个字符")
    private String newPassword;
}
