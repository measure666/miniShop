package com.west2online.minishopmanagement.server.service.impl;

import com.west2online.minishopmanagement.server.mapper.UserMapper;
import com.west2online.minishopmanagement.server.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;
}
