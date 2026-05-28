package com.learning.controller;

import com.learning.common.Result;
import com.learning.dto.ChangePasswordRequest;
import com.learning.dto.UpdateProfileRequest;
import com.learning.entity.User;
import com.learning.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理 Controller
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/profile")
    public Result<User> getProfile() {
        Long userId = getCurrentUserId();
        User user = userService.getUserById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    /** 修改个人信息（昵称、手机、邮箱） */
    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestBody UpdateProfileRequest request) {
        Long userId = getCurrentUserId();
        User user = userService.updateProfile(userId, request);
        return Result.success("修改成功", user);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<?> changePassword(@RequestBody ChangePasswordRequest request) {
        Long userId = getCurrentUserId();
        userService.changePassword(userId, request);
        return Result.success("密码修改成功");
    }

    /** 从 SecurityContext 获取当前登录用户ID */
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getPrincipal();
    }
}
