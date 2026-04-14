package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.secondhand.entity.User;
import com.secondhand.mapper.UserMapper;
import com.secondhand.utils.JwtUtil;
import com.secondhand.utils.WechatUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private WechatUtil wechatUtil;

    @Autowired
    private com.secondhand.utils.SmsUtil smsUtil;

    public Map<String, Object> login(String code, String phoneCode) {
        // 获取微信openid
        Map<String, String> session = wechatUtil.code2Session(code);
        String openid = session.get("openid");

        // 获取手机号
        String phone = wechatUtil.getPhoneNumber(phoneCode);

        // 查询或创建用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getOpenid, openid));

        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(7));
            user.setStatus(1);
            userMapper.insert(user);
        }

        // 生成token
        String token = jwtUtil.generateToken(user.getId());

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("phone", user.getPhone());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());

        return result;
    }

    public User getUserInfo(Long userId) {
        return userMapper.selectById(userId);
    }

    public void updateUserInfo(Long userId, String nickname, String avatar, Integer gender) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setNickname(nickname);
            user.setAvatar(avatar);
            user.setGender(gender);
            userMapper.updateById(user);
        }
    }

    /**
     * 测试专用登录 - 通过用户ID直接生成token
     * 仅用于开发测试，生产环境请删除此方法
     */
    public Map<String, Object> testLogin(Long userId) {
        User user = userMapper.selectById(userId);
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 生成token
        String token = jwtUtil.generateToken(user.getId());

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("phone", user.getPhone());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        result.put("role", user.getRole());

        return result;
    }

    /**
     * 手机号登录 - 用于普通用户登录
     */
    public Map<String, Object> phoneLogin(String phone) {
        // 查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone));

        if (user == null) {
            // 自动注册新用户
            user = new User();
            user.setOpenid(null);  // 短信登录无openid，设置为null
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(Math.max(0, phone.length() - 4)));
            user.setStatus(1);
            user.setRole(0);
            userMapper.insert(user);
        }

        // 生成token
        String token = jwtUtil.generateToken(user.getId());

        // 返回结果（包含状态，前端可据此判断是否可发布）
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("phone", user.getPhone());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        result.put("role", user.getRole());
        result.put("status", user.getStatus());  // 返回用户状态

        return result;
    }

    /**
     * 发送短信验证码
     */
    public boolean sendSmsCode(String phone) {
        return smsUtil.sendSms(phone);
    }

    /**
     * 手机号+验证码登录
     */
    public Map<String, Object> smsLogin(String phone, String code) {
        // 验证短信验证码
        if (!smsUtil.verifyCode(phone, code)) {
            throw new RuntimeException("验证码错误或已过期");
        }

        // 查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone));

        if (user == null) {
            // 自动注册新用户
            user = new User();
            user.setOpenid(null);  // 短信登录无openid，设置为null
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(Math.max(0, phone.length() - 4)));
            user.setStatus(1);
            user.setRole(0);
            userMapper.insert(user);
        }

        // 生成token
        String token = jwtUtil.generateToken(user.getId());

        // 返回结果（包含状态，前端可据此判断是否可发布）
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("phone", user.getPhone());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        result.put("role", user.getRole());
        result.put("status", user.getStatus());  // 返回用户状态

        return result;
    }

    /**
     * 管理员登录 - 通过手机号和密码登录
     */
    public Map<String, Object> adminLogin(String phone, String password) {
        // 去除空格
        if (phone != null) {
            phone = phone.trim();
        }
        if (password != null) {
            password = password.trim();
        }
        
        // 查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone));

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查是否是管理员 (role=1)
        if (user.getRole() == null || user.getRole() != 1) {
            throw new RuntimeException("非管理员用户，无法登录");
        }

        // 验证密码 (默认管理员密码为admin123)
        if (!"admin123".equals(password)) {
            throw new RuntimeException("密码错误");
        }

        // 生成token
        String token = jwtUtil.generateToken(user.getId());

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("phone", user.getPhone());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        result.put("role", user.getRole());

        return result;
    }

    /**
     * 获取所有用户列表（管理员）
     */
    public List<User> getAllUsers() {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreateTime));
    }

    /**
     * 管理员切换用户状态（禁言/解禁）
     */
    public void toggleUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setStatus(status);
            userMapper.updateById(user);
        }
    }
}
