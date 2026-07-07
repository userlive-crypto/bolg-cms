package com.blog.service;

import com.blog.dto.LoginDTO;
import com.blog.dto.RegisterDTO;
import com.blog.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    void register(RegisterDTO dto);
}
