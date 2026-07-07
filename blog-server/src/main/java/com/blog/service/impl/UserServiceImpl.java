package com.blog.service.impl;

import com.blog.common.PageResult;
import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import com.blog.service.UserService;
import com.blog.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public PageResult<UserVO> page(int page, int pageSize) {
        int p = page < 1 ? 1 : page;
        int size = pageSize < 1 ? 10 : pageSize;
        List<User> users = userMapper.selectPage((p - 1) * size, size);
        List<UserVO> records = users.stream().map(u -> {
            UserVO vo = new UserVO();
            BeanUtils.copyProperties(u, vo);
            return vo;
        }).toList();
        long total = userMapper.countAll();
        return new PageResult<>(records, total, p, size);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        userMapper.updateStatus(id, status);
    }
}
