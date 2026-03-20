package com.example.attendance.repository;

import com.example.attendance.entity.AttendanceException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceExceptionRepository extends JpaRepository<AttendanceException, Long> {
    
    List<AttendanceException> findByEmployeeIdOrderByExceptionDateDesc(Long employeeId);
    
    Optional<AttendanceException> findByEmployeeIdAndExceptionDateAndExceptionType(
            Long employeeId, LocalDate exceptionDate, String exceptionType);
    
    List<AttendanceException> findByStatusOrderByExceptionDateDesc(String status);
    
    List<AttendanceException> findByEmployeeIdAndExceptionDateBetweenOrderByExceptionDateDesc(
            Long employeeId, LocalDate startDate, LocalDate endDate);
}
