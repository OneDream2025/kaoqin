package com.example.attendance.repository;

import com.example.attendance.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {
    
    Optional<LeaveBalance> findByEmployeeIdAndYear(Long employeeId, Integer year);
    
    Optional<LeaveBalance> findByEmployeeId(Long employeeId);
}
