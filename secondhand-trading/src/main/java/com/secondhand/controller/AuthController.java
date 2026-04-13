package com.secondhand.controller;

import com.secondhand.common.Result;
import com.secondhand.entity.User;
import com.secondhand.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 发送短信验证码
     */
    @PostMapping("/send-code")
    public Result<Void> sendSmsCode(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        
        if (phone == null || phone.isEmpty()) {
            return Result.error("手机号不能为空");
        }

        boolean success = authService.sendSmsCode(phone);
        if (success) {
            return Result.success();
        } else {
            return Result.error("发送失败，请稍后重试");
        }
    }

    /**
     * 手机号+验证码登录
     */
    @PostMapping("/sms-login")
    public Result<Map<String, Object>> smsLogin(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");
        
        if (phone == null || phone.isEmpty() || code == null || code.isEmpty()) {
            return Result.error("手机号和验证码不能为空");
        }

        Map<String, Object> result = authService.smsLogin(phone, code);
        return Result.success(result);
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String code = params.get("code");
        String phoneCode = params.get("phoneCode");
        String phone = params.get("phone");
        
        // 如果提供了手机号，直接使用手机号登录
        if (phone != null && !phone.isEmpty()) {
            Map<String, Object> result = authService.phoneLogin(phone);
            return Result.success(result);
        }
        
        if (code == null || code.isEmpty()) {
            return Result.error("登录参数错误");
        }

        Map<String, Object> result = authService.login(code, phoneCode);
        return Result.success(result);
    }

    @GetMapping("/userinfo")
    public Result<User> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserInfo(userId);
        return Result.success(user);
    }

    @PostMapping("/update")
    public Result<Void> updateUserInfo(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long userId = (Long) request.getAttribute("userId");
        String nickname = (String) params.get("nickname");
        String avatar = (String) params.get("avatar");
        Integer gender = params.get("gender") != null ? Integer.valueOf(params.get("gender").toString()) : null;
        
        authService.updateUserInfo(userId, nickname, avatar, gender);
        return Result.success();
    }

    /**
     * 测试专用登录接口 - 通过用户ID直接获取token
     * 仅用于开发测试，生产环境请删除此接口
     */
    @PostMapping("/test-login")
    public Result<Map<String, Object>> testLogin(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        
        if (userId == null || userId <= 0) {
            return Result.error("用户ID无效");
        }

        Map<String, Object> result = authService.testLogin(userId);
        return Result.success(result);
    }

    /**
     * 管理员登录接口 - 通过手机号和密码登录
     */
    @PostMapping("/admin-login")
    public Result<Map<String, Object>> adminLogin(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String password = params.get("password");
        
        if (phone == null || phone.isEmpty() || password == null || password.isEmpty()) {
            return Result.error("手机号和密码不能为空");
        }

        Map<String, Object> result = authService.adminLogin(phone, password);
        return Result.success(result);
    }

    /**
     * 获取用户列表（管理员）
     */
    @GetMapping("/admin/users")
    public Result<java.util.List<com.secondhand.entity.User>> adminGetUsers() {
        return Result.success(authService.getAllUsers());
    }

    /**
     * 管理员切换用户状态（禁言/解禁）
     */
    @PostMapping("/admin/toggle-user-status")
    public Result<Void> adminToggleUserStatus(@RequestBody java.util.Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        authService.toggleUserStatus(id, status);
        return Result.success();
    }
}
