package com.blog.controller;

import com.blog.common.PageResult;
import com.blog.common.Result;
import com.blog.security.LoginUser;
import com.blog.security.UserContext;
import com.blog.service.UserService;
import com.blog.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public Result<PageResult<UserVO>> list(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int pageSize) {
        requireAdmin();
        return Result.ok(userService.page(page, pageSize));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        requireAdmin();
        userService.updateStatus(id, status);
        return Result.ok();
    }

    private void requireAdmin() {
        LoginUser user = UserContext.getCurrentUser();
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new com.blog.common.BusinessException(40300, "无权限访问");
        }
    }
}
