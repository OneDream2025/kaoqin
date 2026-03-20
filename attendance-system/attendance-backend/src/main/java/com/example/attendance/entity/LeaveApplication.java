package com.example.attendance.entity;

import javax.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "leave_applications")
public class LeaveApplication {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long employeeId;
    
    @Column(nullable = false)
    private String leaveType; // annual, sick, personal, marriage, maternity, funeral
    
    @Column(nullable = false)
    private LocalDate startDate;
    
    @Column(nullable = false)
    private LocalDate endDate;
    
    @Column(nullable = false)
    private Integer days;
    
    @Column(nullable = false)
    private String reason;
    
    private String emergencyContact;
    
    private Boolean isEmergency;
    
    @Column(nullable = false)
    private String status; // pending, approved, rejected, cancelled
    
    private String approvalRemark;
    
    private Long approverId;
    
    private LocalDateTime approvalTime;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (status == null) {
            status = "pending";
        }
        if (isEmergency == null) {
            isEmergency = false;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
