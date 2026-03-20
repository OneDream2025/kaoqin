package com.example.attendance.repository;

import com.example.attendance.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    
    Optional<AttendanceRecord> findByEmployeeIdAndCheckinDate(Long employeeId, LocalDate checkinDate);
    
    List<AttendanceRecord> findByEmployeeIdOrderByCheckinDateDesc(Long employeeId);
    
    List<AttendanceRecord> findByEmployeeIdAndCheckinDateBetween(
            Long employeeId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT a FROM AttendanceRecord a WHERE a.employeeId = ?1 AND FUNCTION('strftime', '%Y-%m', a.checkinDate) = ?2 ORDER BY a.checkinDate DESC")
    List<AttendanceRecord> findByEmployeeIdAndMonth(Long employeeId, String month);
    
    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.employeeId = ?1 AND a.status = ?2 AND FUNCTION('strftime', '%Y-%m', a.checkinDate) = ?3")
    Integer countByEmployeeIdAndStatusAndMonth(Long employeeId, String status, String month);
}
