package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.common.PageResult;
import com.oa.entity.User;
import com.oa.mapper.UserMapper;
import com.oa.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService extends ServiceImpl<UserMapper, User> {

    private final JwtUtil jwtUtil;

    private static final String PASSWORD_SALT = "oa_elearning_2026";

    public Map<String, Object> login(String username, String password) {
        User user = lambdaQuery()
                .eq(User::getUsername, username)
                .one();

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (!user.getPassword().equals(encryptPassword(password))) {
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

    public Map<String, Object> register(String username, String password, String realName,
                                         String email, String phone, String department) {
        long count = lambdaQuery().eq(User::getUsername, username).count();
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(encryptPassword(password));
        user.setRealName(realName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setDepartment(department);
        user.setRole("user");
        user.setStatus(1);
        save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", buildUserInfo(user));

        log.info("用户注册成功: {}", username);
        return result;
    }

    public Map<String, Object> getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return buildUserInfo(user);
    }

    public PageResult<User> pageList(String keyword, Integer status, int page, int size) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getDepartment, keyword));
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> pageResult = page(new Page<>(page, size), wrapper);
        pageResult.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, size);
    }

    public void updateUserStatus(Long userId, Integer status) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setStatus(status);
        updateById(user);
        log.info("更新用户状态: userId={}, status={}", userId, status);
    }

    private String encryptPassword(String rawPassword) {
        return DigestUtils.md5DigestAsHex((rawPassword + PASSWORD_SALT).getBytes());
    }

    private Map<String, Object> buildUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("realName", user.getRealName());
        info.put("avatar", user.getAvatar());
        info.put("department", user.getDepartment());
        info.put("role", user.getRole());
        info.put("email", user.getEmail());
        info.put("phone", user.getPhone());
        return info;
    }
}
