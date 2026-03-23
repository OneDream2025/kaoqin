package com.attendance.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class UserCreateRequest {
    
    @NotBlank(message = "Username cannot be empty")
    private String username;
    
    @NotBlank(message = "Password cannot be empty")
    private String password;
    
    private String realName;
    
    private String role;
    
    private Long employeeId;
}
