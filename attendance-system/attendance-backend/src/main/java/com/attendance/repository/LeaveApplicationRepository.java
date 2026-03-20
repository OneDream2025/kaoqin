package com.attendance.repository;

import com.attendance.entity.LeaveApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, Long> {

    List<LeaveApplication> findByEmployeeIdOrderByCreateTimeDesc(Long employeeId);

    Page<LeaveApplication> findByEmployeeIdOrderByCreateTimeDesc(Long employeeId, Pageable pageable);

    @Query("SELECT la FROM LeaveApplication la WHERE la.employeeId = :employeeId " +
           "AND la.status = :status ORDER BY la.createTime DESC")
    List<LeaveApplication> findByEmployeeIdAndStatus(
            @Param("employeeId") Long employeeId,
            @Param("status") String status);

    @Query("SELECT la FROM LeaveApplication la WHERE la.employeeId = :employeeId " +
           "AND la.startDate <= :endDate AND la.endDate >= :startDate AND la.status = 'approved'")
    List<LeaveApplication> findApprovedLeaveByEmployeeIdAndDateRange(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(la) FROM LeaveApplication la WHERE la.employeeId = :employeeId " +
           "AND la.startDate <= :endDate AND la.endDate >= :startDate AND la.status = 'approved'")
    Integer countApprovedLeaveByEmployeeIdAndDateRange(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(la) FROM LeaveApplication la WHERE la.employeeId = :employeeId " +
           "AND la.startDate <= :endDate AND la.endDate >= :startDate")
    Integer countByEmployeeIdAndDateRange(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
