package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.dto.ChangePasswordRequest;
import com.attendance.dto.LoginRequest;
import com.attendance.dto.LoginResponse;
import com.attendance.entity.User;
import com.attendance.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/user")
@lombok.RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Result<User> result = userService.login(request.getUsername(), request.getPassword());
        if (result.getCode() != 200) {
            return Result.error(result.getCode(), result.getMessage());
        }
        User user = result.getData();
        LoginResponse response = new LoginResponse(user.getId(), user.getUsername(), user.getName(), user.getRole());
        return Result.success("登录成功", response);
    }

    /**
     * 创建用户
     */
    @PostMapping
    public Result<User> create(@Valid @RequestBody User user) {
        return userService.create(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping
    public Result<User> update(@RequestBody User user) {
        return userService.update(user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return userService.delete(id);
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    /**
     * 查询所有用户
     */
    @GetMapping("/list")
    public Result<List<User>> getAll() {
        return userService.getAll();
    }

    /**
     * 根据用户名查询用户
     */
    @GetMapping("/username/{username}")
    public Result<User> getByUsername(@PathVariable String username) {
        return userService.getByUsername(username);
    }

    /**
     * 修改密码
     */
    @PostMapping("/{id}/change-password")
    public Result<User> changePassword(@PathVariable Long id, @Valid @RequestBody ChangePasswordRequest request) {
        return userService.changePassword(id, request.getOldPassword(), request.getNewPassword());
    }
}
