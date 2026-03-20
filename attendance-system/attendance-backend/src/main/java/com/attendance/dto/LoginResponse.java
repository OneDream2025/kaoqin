package com.attendance.dto;

import lombok.Data;

@Data
public class LoginResponse {

    private String token;

    private Long userId;

    private String username;

    private String name;

    private String department;

    private String email;

    private String phone;

    private String avatar;

    private String role;

    private String position;
}
