package com.attendance.service;

import com.attendance.common.Result;
import com.attendance.entity.User;
import java.util.List;

public interface UserService {

    Result<User> login(String username, String password);

    Result<User> create(User user);

    Result<User> update(User user);

    Result<Void> delete(Long id);

    Result<User> getById(Long id);

    Result<List<User>> getAll();

    Result<User> getByUsername(String username);

    Result<User> changePassword(Long id, String oldPassword, String newPassword);
}
