package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.common.PageResult;
import com.oa.entity.User;
import com.oa.mapper.UserMapper;
import com.oa.util.JwtUtil;
import com.oa.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService extends ServiceImpl<UserMapper, User> {

    private final JwtUtil jwtUtil;

    public Map<String, Object> login(String username, String password) {
        User user = lambdaQuery()
                .eq(User::getUsername, username)
                .one();

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (!PasswordUtil.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", buildUserInfo(user));
        
        log.info("用户登录成功: {}", username);
        return result;
    }

    public Map<String, Object> register(User user) {
        User existing = lambdaQuery().eq(User::getUsername, user.getUsername()).one();
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }

        existing = lambdaQuery().eq(User::getEmail, user.getEmail()).one();
        if (existing != null) {
            throw new RuntimeException("邮箱已被注册");
        }

        user.setPassword(PasswordUtil.encode(user.getPassword()));
        user.setRole("user");
        user.setStatus(1);
        save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", buildUserInfo(user));
        
        log.info("用户注册成功: {}", user.getUsername());
        return result;
    }

    public PageResult<User> pageList(String keyword, Integer status, int page, int size) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .like(StringUtils.hasText(keyword), User::getUsername, keyword)
                .or()
                .like(StringUtils.hasText(keyword), User::getRealName, keyword)
                .or()
                .like(StringUtils.hasText(keyword), User::getEmail, keyword)
                .eq(status != null, User::getStatus, status)
                .orderByDesc(User::getCreateTime);
        Page<User> result = page(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void toggleStatus(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if ("admin".equals(user.getRole())) {
            throw new RuntimeException("不能禁用管理员账号");
        }
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        updateById(user);
    }

    public Map<String, Object> getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return buildUserInfo(user);
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("realName", user.getRealName());
        info.put("avatar", user.getAvatar());
        info.put("department", user.getDepartment());
        info.put("role", user.getRole());
        return info;
    }
}
