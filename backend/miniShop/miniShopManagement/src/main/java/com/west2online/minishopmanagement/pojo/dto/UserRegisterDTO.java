package com.west2online.minishopmanagement.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegisterDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 32, message = "用户名长度应为4到32个字符")
    private String username;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 32, message = "姓名长度应不大于32个字符")
    private String name;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度应为6到32个字符")
    private String password;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^[0-9]{11}$" ,message = "手机号必须为11位数字")
    private String phone;

    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "^[男女]$",message = "性别必须为男或女")
    private String sex;
}
