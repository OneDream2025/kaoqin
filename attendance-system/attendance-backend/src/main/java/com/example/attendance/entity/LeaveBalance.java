package com.example.attendance.entity;

import javax.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "leave_balances")
public class LeaveBalance {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long employeeId;
    
    @Column(nullable = false)
    private Integer annualLeave; // 年假余额
    
    @Column(nullable = false)
    private Integer sickLeave; // 病假余额
    
    @Column(nullable = false)
    private Integer personalLeaveUsed; // 事假已用
    
    private Integer marriageLeave; // 婚假余额
    
    private Integer maternityLeave; // 产假余额
    
    private Integer funeralLeave; // 丧假余额
    
    private Integer year; // 年度
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
