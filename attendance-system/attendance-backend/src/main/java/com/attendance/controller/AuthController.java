package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.Employee;
import com.attendance.repository.EmployeeRepository;
import com.attendance.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, Employee> tokenStore = new HashMap<>();

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        log.info("User login attempt: {}", request.getUsername());

        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return Result.error("Username cannot be empty");
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return Result.error("Password cannot be empty");
        }

        Optional<Employee> employeeOpt = employeeRepository.findByEmployeeNo(request.getUsername());
        if (!employeeOpt.isPresent()) {
            return Result.error("User does not exist");
        }

        Employee employee = employeeOpt.get();

        if (!passwordEncoder.matches(request.getPassword(), employee.getPassword())) {
            return Result.error("Incorrect password");
        }

        if (!"active".equals(employee.getStatus())) {
            return Result.error("Account has been disabled");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        tokenStore.put(token, employee);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(employee.getId());
        response.setUsername(employee.getEmployeeNo());
        response.setName(employee.getName());
        response.setRole(employee.getRole());
        response.setDepartment(employee.getDepartment());
        response.setPosition(employee.getPosition());

        log.info("Login successful: {} - {}", employee.getEmployeeNo(), employee.getName());
        return Result.success(response);
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            tokenStore.remove(token);
        }
        return Result.success();
    }

    @GetMapping("/userinfo")
    public Result<UserInfoVO> userinfo(@RequestHeader("Authorization") String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Result.error(401, "Unauthorized");
        }

        String token = authorization.substring(7);
        Employee employee = tokenStore.get(token);
        if (employee == null) {
            return Result.error(401, "Invalid token");
        }

        UserInfoVO vo = new UserInfoVO();
        vo.setId(employee.getId());
        vo.setEmployeeNo(employee.getEmployeeNo());
        vo.setName(employee.getName());
        vo.setDepartment(employee.getDepartment());
        vo.setPosition(employee.getPosition());
        vo.setPhone(employee.getPhone());
        vo.setEmail(employee.getEmail());
        vo.setRole(employee.getRole());

        return Result.success(vo);
    }
}
