package com.example.attendance.entity;

import javax.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "attendance_exceptions")
public class AttendanceException {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long employeeId;
    
    @Column(nullable = false)
    private LocalDate exceptionDate;
    
    @Column(nullable = false)
    private String exceptionType; // late, early, absent, forget_checkin, forget_checkout
    
    private String description;
    
    private String status; // pending, handled, ignored
    
    private String processRemark;
    
    private LocalDateTime handleTime;
    
    private Long handlerId;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (status == null) {
            status = "pending";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
