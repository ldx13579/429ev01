package com.ie.controller;

import com.ie.common.Result;
import com.ie.entity.User;
import com.ie.service.AuthService;
import com.ie.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "认证管理", description = "用户登录、注册、密码修改等接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestParam String username, @RequestParam String password) {
        return Result.success(authService.login(username, password));
    }
    
    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Boolean> register(@RequestBody User user) {
        return Result.success(authService.register(user));
    }
    
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public Result<User> getUserInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未授权");
        }
        return Result.success(authService.getUserInfo(userId));
    }
    
    @Operation(summary = "修改密码")
    @PostMapping("/password")
    public Result<Boolean> updatePassword(@RequestParam String oldPassword, @RequestParam String newPassword) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未授权");
        }
        return Result.success(authService.updatePassword(userId, oldPassword, newPassword));
    }
}
