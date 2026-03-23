package com.attendance.service;

import com.attendance.common.Result;
import com.attendance.dto.*;
import java.util.List;

public interface UserService {

    Result<LoginResponse> login(LoginRequest request);

    Result<UserDTO> create(UserRequest request);

    Result<UserDTO> update(Long id, UserRequest request);

    Result<Void> delete(Long id);

    Result<UserDTO> getById(Long id);

    Result<List<UserDTO>> getAll();

    Result<UserDTO> getCurrentUser(String username);

    Result<Void> changePassword(Long id, String oldPassword, String newPassword);
}
