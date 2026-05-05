package com.example.schedule.service;

import com.example.schedule.mapper.UserMapper;
import com.example.schedule.model.UserEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public UserEntity create(UserEntity user) {
        userMapper.insert(user);
        return user;
    }

    public UserEntity get(Long id) {
        return userMapper.selectById(id);
    }

    public List<UserEntity> list() {
        return userMapper.selectList(null);
    }
}
