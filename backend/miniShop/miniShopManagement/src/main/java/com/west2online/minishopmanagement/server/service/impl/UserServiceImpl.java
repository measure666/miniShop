package com.west2online.minishopmanagement.server.service.impl;

import com.west2online.minishopmanagement.common.constant.UserConstant;
import com.west2online.minishopmanagement.common.context.BaseContext;
import com.west2online.minishopmanagement.common.exception.UserException;
import com.west2online.minishopmanagement.pojo.dto.UserLoginDTO;
import com.west2online.minishopmanagement.pojo.dto.UserPasswordDTO;
import com.west2online.minishopmanagement.pojo.dto.UserRegisterDTO;
import com.west2online.minishopmanagement.pojo.dto.UserUpdateDTO;
import com.west2online.minishopmanagement.pojo.entity.User;
import com.west2online.minishopmanagement.pojo.vo.UserInfoVO;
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

    /**
     * 用户注册
     * @param userRegisterDTO
     */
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

        userMapper.insert(user);
    }

    /**
     * 用户登录
     * @param userLoginDTO
     * @return
     */
    @Override
    public User login(UserLoginDTO userLoginDTO) {
        String username = userLoginDTO.getUsername();
        String password = userLoginDTO.getPassword();

        //查询用户
        User user = userMapper.getByUsername(username);
        if(user == null){
            throw new UserException(UserConstant.LOGIN_ERROR);
        }

        //密码校验
        if(!passwordEncoder.matches(password,user.getPassword())){
            throw new UserException(UserConstant.LOGIN_ERROR);
        }

        return user;
    }

    /**
     * 查询用户基本信息
     * @return
     */
    @Override
    public UserInfoVO getInfo() {
        Long id = BaseContext.getCurrentId();
        User user = userMapper.getById(id);

        if(user == null){
            throw new UserException(UserConstant.USER_NOT_FOUND);
        }

        UserInfoVO userInfoVO = UserInfoVO.builder()
                .id(id)
                .name(user.getName())
                .username(user.getUsername())
                .phone(user.getPhone())
                .sex(user.getSex())
                .build();

        return userInfoVO;
    }

    /**
     * 更新用户基本信息
     * @param userUpdateDTO
     * @return
     */
    @Override
    public void update(UserUpdateDTO userUpdateDTO) {
        User user = new User();
        BeanUtils.copyProperties(userUpdateDTO,user);

        user.setId(BaseContext.getCurrentId());
        user.setUpdateTime(LocalDateTime.now());

        int rows = userMapper.update(user);

        if(rows == 0){
            throw new UserException(UserConstant.UPDATE_ERROR);
        }
    }

    /**
     * 修改密码
     * @param userPasswordDTO
     */
    @Override
    public void updatePassword(UserPasswordDTO userPasswordDTO) {
        Long id = BaseContext.getCurrentId();
        User oldUser = userMapper.getById(id);
        if(oldUser == null){
            throw new UserException(UserConstant.USER_NOT_FOUND);
        }

        if(!passwordEncoder.matches(userPasswordDTO.getOldPassword(), oldUser.getPassword())){
            throw new UserException(UserConstant.OLD_PASSWORD_ERROR);
        }

        User user = User.builder()
                .id(id)
                .password(passwordEncoder.encode(userPasswordDTO.getNewPassword()))
                .updateTime(LocalDateTime.now())
                .build();

        int rows = userMapper.update(user);
        if(rows == 0){
            throw new UserException(UserConstant.UPDATE_ERROR);
        }
    }
}
