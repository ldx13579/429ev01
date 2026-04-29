package com.ie.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ie.common.BusinessException;
import com.ie.entity.User;
import com.ie.mapper.UserMapper;
import com.ie.utils.JwtUtils;
import com.ie.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    
    public Map<String, Object> login(String username, String password) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }
        
        if (!SecurityUtils.matchesPassword(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        
        return result;
    }
    
    public User getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }
    
    public boolean register(User user) {
        User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));
        
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }
        
        user.setPassword(SecurityUtils.encodePassword(user.getPassword()));
        user.setStatus(1);
        
        return userMapper.insert(user) > 0;
    }
    
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (!SecurityUtils.matchesPassword(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        user.setPassword(SecurityUtils.encodePassword(newPassword));
        return userMapper.updateById(user) > 0;
    }
}
