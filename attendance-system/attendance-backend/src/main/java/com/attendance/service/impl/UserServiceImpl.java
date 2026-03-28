package com.attendance.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.attendance.common.Result;
import com.attendance.entity.User;
import com.attendance.repository.UserRepository;
import com.attendance.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    /**
     * 转换User对象，移除敏感信息（密码）
     */
    private User convertToResponse(User user) {
        User result = new User();
        result.setId(user.getId());
        result.setUsername(user.getUsername());
        result.setName(user.getName());
        result.setRole(user.getRole());
        result.setPhone(user.getPhone());
        result.setEmail(user.getEmail());
        result.setStatus(user.getStatus());
        result.setCreateTime(user.getCreateTime());
        result.setUpdateTime(user.getUpdateTime());
        return result;
    }

    @Override
    public Result<User> login(String username, String password) {
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            return Result.error("用户名或密码不能为空");
        }

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }

        User user = userOpt.get();
        if (!"active".equals(user.getStatus())) {
            return Result.error("用户已被禁用");
        }

        // 密码加密验证
        String encryptedPassword = DigestUtil.md5Hex(password);
        if (!encryptedPassword.equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        return Result.success("登录成功", convertToResponse(user));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<User> create(User user) {
        if (StrUtil.isBlank(user.getUsername()) || StrUtil.isBlank(user.getPassword())) {
            return Result.error("用户名和密码不能为空");
        }

        if (StrUtil.isBlank(user.getName())) {
            return Result.error("姓名不能为空");
        }

        if (userRepository.existsByUsername(user.getUsername())) {
            return Result.error("用户名已存在");
        }

        // 确保必填字段有默认值
        if (StrUtil.isBlank(user.getRole())) {
            user.setRole("USER");
        }
        if (StrUtil.isBlank(user.getStatus())) {
            user.setStatus("active");
        }

        // 密码加密存储
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));

        User saved = userRepository.save(user);
        return Result.success("创建成功", convertToResponse(saved));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<User> update(User user) {
        Optional<User> existingOpt = userRepository.findById(user.getId());
        if (!existingOpt.isPresent()) {
            return Result.error("用户不存在");
        }

        User existing = existingOpt.get();
        if (user.getUsername() != null && !user.getUsername().equals(existing.getUsername())) {
            if (userRepository.existsByUsername(user.getUsername())) {
                return Result.error("用户名已存在");
            }
            existing.setUsername(user.getUsername());
        }

        if (user.getName() != null) {
            existing.setName(user.getName());
        }
        if (user.getRole() != null) {
            existing.setRole(user.getRole());
        }
        if (user.getPhone() != null) {
            existing.setPhone(user.getPhone());
        }
        if (user.getEmail() != null) {
            existing.setEmail(user.getEmail());
        }
        if (user.getStatus() != null) {
            existing.setStatus(user.getStatus());
        }

        User updated = userRepository.save(existing);
        return Result.success("更新成功", convertToResponse(updated));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(Long id) {
        if (!userRepository.existsById(id)) {
            return Result.error("用户不存在");
        }
        userRepository.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<User> getById(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }
        return Result.success(convertToResponse(userOpt.get()));
    }

    @Override
    public Result<List<User>> getAll() {
        List<User> users = userRepository.findAll();
        List<User> result = users.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return Result.success(result);
    }

    @Override
    public Result<User> getByUsername(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }
        return Result.success(convertToResponse(userOpt.get()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<User> changePassword(Long id, String oldPassword, String newPassword) {
        if (StrUtil.isBlank(oldPassword) || StrUtil.isBlank(newPassword)) {
            return Result.error("原密码和新密码不能为空");
        }

        Optional<User> userOpt = userRepository.findById(id);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }

        User user = userOpt.get();
        String encryptedOldPassword = DigestUtil.md5Hex(oldPassword);
        if (!encryptedOldPassword.equals(user.getPassword())) {
            return Result.error("原密码错误");
        }

        user.setPassword(DigestUtil.md5Hex(newPassword));
        User updated = userRepository.save(user);
        return Result.success("密码修改成功", convertToResponse(updated));
    }
}
