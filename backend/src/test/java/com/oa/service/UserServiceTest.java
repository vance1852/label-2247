package com.oa.service;

import com.oa.entity.User;
import com.oa.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("用户服务测试")
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        User existingUser = userMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getUsername, "admin")
        );
        
        if (existingUser == null) {
            User user = new User();
            user.setUsername("admin");
            user.setPassword("bf23adcb91fc4d8022fe1c9a6b55f0a2");
            user.setRealName("管理员");
            user.setDepartment("信息技术部");
            user.setRole("admin");
            user.setStatus(1);
            userMapper.insert(user);
        }
    }

    @Test
    @DisplayName("登录成功")
    void testLoginSuccess() {
        Map<String, Object> result = userService.login("admin", "123456");
        
        assertNotNull(result);
        assertNotNull(result.get("token"));
        assertNotNull(result.get("userInfo"));
        
        Map<String, Object> userInfo = (Map<String, Object>) result.get("userInfo");
        assertEquals("admin", userInfo.get("username"));
    }

    @Test
    @DisplayName("登录失败 - 用户不存在")
    void testLoginUserNotFound() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login("nonexistent", "123456");
        });
        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("登录失败 - 密码错误")
    void testLoginWrongPassword() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login("admin", "wrongpassword");
        });
        assertEquals("密码错误", exception.getMessage());
    }

    @Test
    @DisplayName("获取用户信息")
    void testGetUserInfo() {
        User user = userMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getUsername, "admin")
        );
        
        Map<String, Object> userInfo = userService.getUserInfo(user.getId());
        
        assertNotNull(userInfo);
        assertEquals("admin", userInfo.get("username"));
        assertEquals("管理员", userInfo.get("realName"));
    }

    @Test
    @DisplayName("获取用户信息 - 用户不存在")
    void testGetUserInfoNotFound() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.getUserInfo(99999L);
        });
        assertEquals("用户不存在", exception.getMessage());
    }
}
