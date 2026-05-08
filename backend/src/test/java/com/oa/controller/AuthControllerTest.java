package com.oa.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.entity.User;
import com.oa.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("认证接口测试")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    private String token;

    @BeforeEach
    void setUp() throws Exception {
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

        // 获取token
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("username", "admin");
        loginRequest.put("password", "123456");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);
        if (responseMap.get("data") != null) {
            Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
            token = (String) data.get("token");
        }
    }

    @Test
    @DisplayName("登录成功")
    void testLoginSuccess() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("username", "admin");
        request.put("password", "123456");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").exists())
                .andExpect(jsonPath("$.data.userInfo.username").value("admin"));
    }

    @Test
    @DisplayName("登录失败 - 用户名为空")
    void testLoginFailWithEmptyUsername() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("username", "");
        request.put("password", "123456");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("登录失败 - 密码错误")
    void testLoginFailWithWrongPassword() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("username", "admin");
        request.put("password", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("密码错误"));
    }

    @Test
    @DisplayName("登录失败 - 用户不存在")
    void testLoginFailWithNonExistentUser() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("username", "nonexistent");
        request.put("password", "123456");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("用户不存在"));
    }

    @Test
    @DisplayName("获取用户信息成功")
    void testGetUserInfoSuccess() throws Exception {
        mockMvc.perform(get("/api/auth/userInfo")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("admin"));
    }

    @Test
    @DisplayName("获取用户信息失败 - 无token")
    void testGetUserInfoWithoutToken() throws Exception {
        mockMvc.perform(get("/api/auth/userInfo"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("获取用户信息失败 - 无效token")
    void testGetUserInfoWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/auth/userInfo")
                .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("退出登录")
    void testLogout() throws Exception {
        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
