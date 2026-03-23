package com.attendance.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    
    private Long id;
    
    private String realName;
    
    private String role;
    
    private Long employeeId;
    
    private String status;
}
