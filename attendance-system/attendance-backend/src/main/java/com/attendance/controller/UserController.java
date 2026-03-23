package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.dto.LoginRequest;
import com.attendance.dto.LoginResponse;
import com.attendance.dto.UserCreateRequest;
import com.attendance.dto.UserUpdateRequest;
import com.attendance.entity.User;
import com.attendance.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@lombok.RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return userService.login(loginRequest);
    }

    @PostMapping
    public Result<User> create(@Valid @RequestBody UserCreateRequest request) {
        return userService.create(request);
    }

    @PutMapping
    public Result<User> update(@RequestBody UserUpdateRequest request) {
        return userService.update(request);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return userService.delete(id);
    }

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @GetMapping("/list")
    public Result<List<User>> getAll() {
        return userService.getAll();
    }

    @GetMapping("/username/{username}")
    public Result<User> getByUsername(@PathVariable String username) {
        return userService.getByUsername(username);
    }

    @PutMapping("/password/{id}")
    public Result<Void> changePassword(@PathVariable Long id, @RequestBody Map<String, String> passwordMap) {
        String oldPassword = passwordMap.get("oldPassword");
        String newPassword = passwordMap.get("newPassword");
        return userService.changePassword(id, oldPassword, newPassword);
    }
}
