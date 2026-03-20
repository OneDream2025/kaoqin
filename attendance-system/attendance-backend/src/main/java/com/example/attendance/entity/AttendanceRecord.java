package com.example.attendance.entity;

import javax.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "attendance_records")
public class AttendanceRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long employeeId;
    
    @Column(nullable = false)
    private LocalDate checkinDate;
    
    private LocalDateTime checkinTime;
    
    private LocalDateTime checkoutTime;
    
    private String checkinLocation;
    
    private String checkoutLocation;
    
    private Integer workHours;
    
    @Column(nullable = false)
    private String checkinMethod; // face, fingerprint, qrcode, gps
    
    private String checkoutMethod;
    
    private Double checkinLatitude;
    
    private Double checkinLongitude;
    
    private Double checkoutLatitude;
    
    private Double checkoutLongitude;
    
    @Column(nullable = false)
    private String status; // normal, late, early, absent, leave
    
    private String checkinStatus; // normal, late
    
    private String checkoutStatus; // normal, early
    
    private String locationValid; // valid, invalid
    
    private String remark;
    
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
