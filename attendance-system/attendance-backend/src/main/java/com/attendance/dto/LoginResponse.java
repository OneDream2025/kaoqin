package com.attendance.dto;

import lombok.Data;

@Data
public class LoginResponse {

    private Long id;
    private String username;
    private String name;
    private String role;
    private String token;

    public LoginResponse(Long id, String username, String name, String role) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.role = role;
        // 简单生成token，实际项目可以使用JWT
        this.token = java.util.UUID.randomUUID().toString();
    }
}
