package com.example.aiqa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aiqa.dto.LoginRequest;
import com.example.aiqa.dto.UserLoginResponse;
import com.example.aiqa.entity.AppUser;
import com.example.aiqa.exception.BusinessException;
import com.example.aiqa.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public UserLoginResponse login(LoginRequest request) {
        AppUser user = userMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getUsername, request.getUsername()));
        if (user == null || user.getStatus() == 0 || !user.getPassword().equals(request.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        return new UserLoginResponse(user.getId(), user.getUsername(), user.getNickname());
    }

    public void requireUser(Long userId) {
        AppUser user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == 0) {
            throw new BusinessException(404, "用户不存在或已禁用");
        }
    }
}
