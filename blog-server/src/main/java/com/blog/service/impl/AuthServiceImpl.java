package com.blog.service.impl;

import com.blog.common.BusinessException;
import com.blog.dto.LoginDTO;
import com.blog.dto.RegisterDTO;
import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import com.blog.security.JwtUtil;
import com.blog.service.AuthService;
import com.blog.vo.LoginVO;
import com.blog.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.findByUsername(dto.getUsername());
        // 测试项目：密码明文比较，不做加密
        if (user == null || !user.getPassword().equals(dto.getPassword())) {
            throw new BusinessException(40001, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(40003, "账号已被禁用");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserInfo(userVO);
        return vo;
    }

    @Override
    public void register(RegisterDTO dto) {
        if (userMapper.findByUsername(dto.getUsername()) != null) {
            throw new BusinessException(40002, "用户名已存在");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        // 测试项目：密码明文存储，不做加密
        user.setPassword(dto.getPassword());
        user.setNickname(dto.getNickname() == null ? dto.getUsername() : dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);
    }
}
