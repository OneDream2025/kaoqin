package com.example.attendance.repository;

import com.example.attendance.entity.LeaveApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, Long> {
    
    List<LeaveApplication> findByEmployeeIdOrderByCreateTimeDesc(Long employeeId);
    
    List<LeaveApplication> findByStatusOrderByCreateTimeDesc(String status);
    
    List<LeaveApplication> findByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long employeeId, LocalDate date1, LocalDate date2);
    
    List<LeaveApplication> findByEmployeeIdAndLeaveTypeAndStatus(Long employeeId, String leaveType, String status);
}
