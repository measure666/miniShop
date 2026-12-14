package com.west2online.minishopmanagement.server.service;

import com.west2online.minishopmanagement.pojo.dto.UserLoginDTO;
import com.west2online.minishopmanagement.pojo.dto.UserPasswordDTO;
import com.west2online.minishopmanagement.pojo.dto.UserRegisterDTO;
import com.west2online.minishopmanagement.pojo.dto.UserUpdateDTO;
import com.west2online.minishopmanagement.pojo.entity.User;
import com.west2online.minishopmanagement.pojo.vo.UserInfoVO;
import jakarta.validation.Valid;

public interface UserService {
    void register(UserRegisterDTO userRegisterDTO);

    User login(UserLoginDTO userLoginDTO);

    UserInfoVO getInfo();

    void update(UserUpdateDTO userUpdateDTO);

    void updatePassword(UserPasswordDTO userPasswordDTO);
}
