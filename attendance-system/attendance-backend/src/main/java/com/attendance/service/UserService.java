package com.attendance.service;

import com.attendance.common.Result;
import com.attendance.dto.LoginRequest;
import com.attendance.dto.LoginResponse;
import com.attendance.dto.UserCreateRequest;
import com.attendance.dto.UserUpdateRequest;
import com.attendance.entity.User;
import java.util.List;

public interface UserService {

    Result<LoginResponse> login(LoginRequest loginRequest);

    Result<User> create(UserCreateRequest request);

    Result<User> update(UserUpdateRequest request);

    Result<Void> delete(Long id);

    Result<User> getById(Long id);

    Result<List<User>> getAll();

    Result<User> getByUsername(String username);

    Result<Void> changePassword(Long id, String oldPassword, String newPassword);
}
