package com.attendance.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "t_leave_balance")
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "annual_leave")
    private Integer annualLeave = 0;

    @Column(name = "annual_used")
    private Integer annualUsed = 0;

    @Column(name = "sick_leave")
    private Integer sickLeave = 0;

    @Column(name = "sick_used")
    private Integer sickUsed = 0;

    @Column(name = "personal_used")
    private Integer personalUsed = 0;

    @Column(name = "year")
    private Integer year;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
