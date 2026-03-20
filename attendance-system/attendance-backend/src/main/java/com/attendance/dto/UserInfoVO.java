package com.attendance.dto;

import lombok.Data;

@Data
public class UserInfoVO {
    private Long id;
    private String employeeNo;
    private String name;
    private String department;
    private String position;
    private String phone;
    private String email;
    private String role;
}
