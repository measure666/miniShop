package com.west2online.minishopmanagement.server.service.impl;

import com.west2online.minishopmanagement.common.constant.UserConstant;
import com.west2online.minishopmanagement.common.exception.UserException;
import com.west2online.minishopmanagement.pojo.dto.UserRegisterDTO;
import com.west2online.minishopmanagement.pojo.entity.User;
import com.west2online.minishopmanagement.server.mapper.UserMapper;
import com.west2online.minishopmanagement.server.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void register(UserRegisterDTO userRegisterDTO) {
        if(userMapper.getByUsername(userRegisterDTO.getUsername()) != null){
            throw new UserException(UserConstant.USERNAME_ALREADY_EXISTS);
        }

        User user = new User();
        BeanUtils.copyProperties(userRegisterDTO,user);

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        int rows = userMapper.insert(user);
        if(rows == 0){
            throw new UserException(UserConstant.UPDATE_ERROR);
        }
    }
}
