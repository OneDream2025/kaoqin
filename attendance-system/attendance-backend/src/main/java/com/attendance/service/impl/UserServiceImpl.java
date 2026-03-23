package com.attendance.service.impl;

import cn.hutool.core.util.StrUtil;
import com.attendance.common.Result;
import com.attendance.config.JwtUtil;
import com.attendance.dto.LoginRequest;
import com.attendance.dto.LoginResponse;
import com.attendance.dto.UserCreateRequest;
import com.attendance.dto.UserUpdateRequest;
import com.attendance.entity.User;
import com.attendance.repository.UserRepository;
import com.attendance.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Override
    public Result<LoginResponse> login(LoginRequest loginRequest) {
        Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());
        if (!userOpt.isPresent()) {
            return Result.error("Username or password is incorrect");
        }

        User user = userOpt.get();
        if (!"active".equals(user.getStatus())) {
            return Result.error("Account is disabled");
        }

        if (!verifyPassword(loginRequest.getPassword(), user.getPassword())) {
            return Result.error("Username or password is incorrect");
        }

        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole(), user.getId());

        LoginResponse response = new LoginResponse(
                token,
                user.getUsername(),
                user.getRole(),
                user.getId(),
                user.getRealName()
        );

        return Result.success(response);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<User> create(UserCreateRequest request) {
        if (StrUtil.isBlank(request.getUsername()) || StrUtil.isBlank(request.getPassword())) {
            return Result.error("Username and password cannot be empty");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            return Result.error("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(encryptPassword(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setRole(StrUtil.isBlank(request.getRole()) ? "user" : request.getRole());
        user.setEmployeeId(request.getEmployeeId());
        user.setStatus("active");

        User saved = userRepository.save(user);
        return Result.success(copyWithoutPassword(saved));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<User> update(UserUpdateRequest request) {
        if (request.getId() == null) {
            return Result.error("User ID is required");
        }

        Optional<User> existingOpt = userRepository.findById(request.getId());
        if (!existingOpt.isPresent()) {
            return Result.error("User not found");
        }

        User existing = existingOpt.get();

        if (StrUtil.isNotBlank(request.getRealName())) {
            existing.setRealName(request.getRealName());
        }
        if (StrUtil.isNotBlank(request.getRole())) {
            existing.setRole(request.getRole());
        }
        if (request.getEmployeeId() != null) {
            existing.setEmployeeId(request.getEmployeeId());
        }
        if (StrUtil.isNotBlank(request.getStatus())) {
            existing.setStatus(request.getStatus());
        }

        User saved = userRepository.save(existing);
        return Result.success(copyWithoutPassword(saved));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(Long id) {
        if (!userRepository.existsById(id)) {
            return Result.error("User not found");
        }
        userRepository.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<User> getById(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (!userOpt.isPresent()) {
            return Result.error("User not found");
        }
        return Result.success(copyWithoutPassword(userOpt.get()));
    }

    @Override
    public Result<List<User>> getAll() {
        List<User> users = userRepository.findAll();
        List<User> result = new java.util.ArrayList<>();
        users.forEach(user -> result.add(copyWithoutPassword(user)));
        return Result.success(result);
    }

    @Override
    public Result<User> getByUsername(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (!userOpt.isPresent()) {
            return Result.error("User not found");
        }
        return Result.success(copyWithoutPassword(userOpt.get()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> changePassword(Long id, String oldPassword, String newPassword) {
        Optional<User> userOpt = userRepository.findById(id);
        if (!userOpt.isPresent()) {
            return Result.error("User not found");
        }

        User user = userOpt.get();
        if (!verifyPassword(oldPassword, user.getPassword())) {
            return Result.error("Old password is incorrect");
        }

        user.setPassword(encryptPassword(newPassword));
        userRepository.save(user);
        return Result.success();
    }

    private String encryptPassword(String password) {
        return org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt());
    }

    private boolean verifyPassword(String rawPassword, String encryptedPassword) {
        try {
            return org.mindrot.jbcrypt.BCrypt.checkpw(rawPassword, encryptedPassword);
        } catch (Exception e) {
            log.error("Password verification failed", e);
            return false;
        }
    }

    private User copyWithoutPassword(User user) {
        User copy = new User();
        copy.setId(user.getId());
        copy.setUsername(user.getUsername());
        copy.setRealName(user.getRealName());
        copy.setRole(user.getRole());
        copy.setEmployeeId(user.getEmployeeId());
        copy.setStatus(user.getStatus());
        copy.setLastLoginTime(user.getLastLoginTime());
        copy.setCreateTime(user.getCreateTime());
        copy.setUpdateTime(user.getUpdateTime());
        return copy;
    }
}
