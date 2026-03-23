package com.attendance.service.impl;

import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.User;
import com.attendance.repository.UserRepository;
import com.attendance.service.UserService;
import com.attendance.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public Result<LoginResponse> login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());

        if (!userOpt.isPresent()) {
            return Result.error("用户名或密码错误");
        }

        User user = userOpt.get();

        if (!"active".equals(user.getStatus())) {
            return Result.error("用户已被禁用");
        }

        boolean passwordValid = validatePassword(request.getPassword(), user.getPassword(), user);
        if (!passwordValid) {
            return Result.error("用户名或密码错误");
        }

        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setRole(user.getRole());

        return Result.success("登录成功", response);
    }

    @Override
    @Transactional
    public Result<UserDTO> create(UserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        BeanUtils.copyProperties(request, user);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user = userRepository.save(user);

        return Result.success("创建成功", convertToDTO(user));
    }

    @Override
    @Transactional
    public Result<UserDTO> update(Long id, UserRequest request) {
        Optional<User> userOpt = userRepository.findById(id);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }

        User user = userOpt.get();

        if (!user.getUsername().equals(request.getUsername()) &&
                userRepository.existsByUsername(request.getUsername())) {
            return Result.error("用户名已存在");
        }

        user.setUsername(request.getUsername());
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());
        user.setStatus(request.getStatus());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        user = userRepository.save(user);

        return Result.success("更新成功", convertToDTO(user));
    }

    @Override
    @Transactional
    public Result<Void> delete(Long id) {
        if (!userRepository.existsById(id)) {
            return Result.error("用户不存在");
        }
        userRepository.deleteById(id);
        return Result.success("删除成功", null);
    }

    @Override
    public Result<UserDTO> getById(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }
        return Result.success(convertToDTO(userOpt.get()));
    }

    @Override
    public Result<List<UserDTO>> getAll() {
        List<User> users = userRepository.findAll();
        List<UserDTO> dtoList = users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @Override
    public Result<UserDTO> getCurrentUser(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }
        return Result.success(convertToDTO(userOpt.get()));
    }

    @Override
    @Transactional
    public Result<Void> changePassword(Long id, String oldPassword, String newPassword) {
        Optional<User> userOpt = userRepository.findById(id);
        if (!userOpt.isPresent()) {
            return Result.error("用户不存在");
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return Result.success("密码修改成功", null);
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }

    private boolean validatePassword(String rawPassword, String storedPassword, User user) {
        if (passwordEncoder.matches(rawPassword, storedPassword)) {
            return true;
        }
        if (rawPassword.equals(storedPassword)) {
            user.setPassword(passwordEncoder.encode(rawPassword));
            return true;
        }
        return false;
    }
}
