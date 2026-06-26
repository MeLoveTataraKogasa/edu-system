package com.edu.controller;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.entity.User;
import com.edu.mapper.UserMapper;
import com.edu.util.JwtUtil;
import com.edu.util.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录控制器
 * 处理用户登录请求，验证用户身份并生成JWT令牌
 */
@RestController
@RequestMapping("/api")
public class LoginController {
    
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder;

    /**
     * 构造函数注入依赖
     * @param userMapper 用户数据访问接口
     * @param jwtUtil JWT工具类
     * @param encoder BCrypt密码编码器
     */
    public LoginController(UserMapper userMapper, JwtUtil jwtUtil, BCryptPasswordEncoder encoder) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    /**
     * 用户登录接口
     * @param params 请求参数，包含username和password
     * @return 登录成功返回token和用户信息，失败返回错误码和消息
     */
    @PostMapping("/login")
    public R<Object> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        
        // 根据用户名查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);
        
        // 用户不存在
        if (user == null) {
            return R.fail(400, "账号不存在");
        }
        
        String storedPassword = user.getPassword();
        // 优先使用BCrypt验证密码
        boolean bcryptMatch = encoder.matches(password, storedPassword);
        
        if (bcryptMatch) {
            String token = jwtUtil.generateToken(user.getId(), user.getRole());
            Map<String, Object> res = new HashMap<>();
            res.put("token", token);
            res.put("user", user);
            return R.success(res);
        }
        
        // 兼容明文密码（仅用于迁移过渡）
        if (password.equals(storedPassword)) {
            String token = jwtUtil.generateToken(user.getId(), user.getRole());
            Map<String, Object> res = new HashMap<>();
            res.put("token", token);
            res.put("user", user);
            return R.success(res);
        }
        
        return R.fail(400, "密码错误");
    }
}