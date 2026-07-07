package com.blog.service;

import com.blog.common.PageResult;
import com.blog.vo.UserVO;

public interface UserService {

    PageResult<UserVO> page(int page, int pageSize);

    void updateStatus(Long id, Integer status);
}
