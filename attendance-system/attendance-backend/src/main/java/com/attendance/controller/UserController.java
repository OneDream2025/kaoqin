package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public Result<UserDTO> create(@Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/{id}")
    public Result<UserDTO> update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return userService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return userService.delete(id);
    }

    @GetMapping("/{id}")
    public Result<UserDTO> getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @GetMapping("/list")
    public Result<List<UserDTO>> getAll() {
        return userService.getAll();
    }

    @GetMapping("/current")
    public Result<UserDTO> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return userService.getCurrentUser(userDetails.getUsername());
        }
        return Result.error("未登录");
    }

    @PostMapping("/{id}/change-password")
    public Result<Void> changePassword(@PathVariable Long id,
                                       @RequestParam String oldPassword,
                                       @RequestParam String newPassword) {
        return userService.changePassword(id, oldPassword, newPassword);
    }
}
