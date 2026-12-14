package com.west2online.minishopmanagement.server.service;

import com.west2online.minishopmanagement.pojo.dto.UserLoginDTO;
import com.west2online.minishopmanagement.pojo.dto.UserRegisterDTO;
import com.west2online.minishopmanagement.pojo.dto.UserUpdateDTO;
import com.west2online.minishopmanagement.pojo.entity.User;
import com.west2online.minishopmanagement.pojo.vo.UserInfoVO;

public interface UserService {
    void register(UserRegisterDTO userRegisterDTO);

    User login(UserLoginDTO userLoginDTO);

    UserInfoVO getInfo();

    void update(UserUpdateDTO userUpdateDTO);
}
