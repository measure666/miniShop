package com.west2online.minishopmanagement.server.controller;

import com.west2online.minishopmanagement.common.context.BaseContext;
import com.west2online.minishopmanagement.common.result.Result;
import com.west2online.minishopmanagement.common.utils.JwtUtil;
import com.west2online.minishopmanagement.pojo.dto.UserLoginDTO;
import com.west2online.minishopmanagement.pojo.dto.UserPasswordDTO;
import com.west2online.minishopmanagement.pojo.dto.UserRegisterDTO;
import com.west2online.minishopmanagement.pojo.dto.UserUpdateDTO;
import com.west2online.minishopmanagement.pojo.entity.User;
import com.west2online.minishopmanagement.pojo.vo.UserInfoVO;
import com.west2online.minishopmanagement.pojo.vo.UserLoginVO;
import com.west2online.minishopmanagement.server.service.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户注册功能
     * @param userRegisterDTO
     * @return
     */
    @PostMapping("/register")
    public Result register(@Valid @RequestBody UserRegisterDTO userRegisterDTO){
        log.info("收到用户注册请求");
        userService.register(userRegisterDTO);
        return Result.success();
    }

    /**
     * 用户退出功能
     * @return
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        log.info("用户退出");
        return Result.success();
    }

    /**
     * 用户登录功能
     * @param userLoginDTO
     * @return
     */
    @PostMapping("/login")
    public Result<UserLoginVO> login(@Valid @RequestBody UserLoginDTO userLoginDTO){
        log.info("收到用户登录请求");
        User user = userService.login(userLoginDTO);

        //登录成功后，生成 JWT 令牌
        String token = jwtUtil.createJwt(user.getId());

        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .name(user.getName())
                .token(token)
                .username(user.getUsername())
                .build();

        return Result.success(userLoginVO);
    }

    /**
     * 查询用户基本信息
     * @return
     */
    @GetMapping("/info")
    public Result<UserInfoVO> getInfo(){
        log.info("用户查询信息");
        UserInfoVO userInfoVO = userService.getInfo();
        return Result.success(userInfoVO);
    }

    /**
     * 更新用户基本信息
     * @param userUpdateDTO
     * @return
     */
    @PutMapping("/info")
    public Result update(@Valid @RequestBody UserUpdateDTO userUpdateDTO){
        log.info("修改个人信息，用户ID：{}", BaseContext.getCurrentId());
        userService.update(userUpdateDTO);
        return Result.success();
    }

    /**
     * 修改密码
     * @param userPasswordDTO
     * @return
     */
    @PutMapping("/password")
    public Result updatePassword(@Valid @RequestBody UserPasswordDTO userPasswordDTO){
        log.info("修改密码，用户ID：{}", BaseContext.getCurrentId());
        userService.updatePassword(userPasswordDTO);
        return Result.success();
    }
}
