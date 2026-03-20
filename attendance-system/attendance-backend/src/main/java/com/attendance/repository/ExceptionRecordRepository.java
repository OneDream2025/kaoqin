package com.attendance.repository;

import com.attendance.entity.ExceptionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExceptionRecordRepository extends JpaRepository<ExceptionRecord, Long> {

    List<ExceptionRecord> findByEmployeeIdOrderByCreateTimeDesc(Long employeeId);

    Page<ExceptionRecord> findByEmployeeIdOrderByCreateTimeDesc(Long employeeId, Pageable pageable);

    List<ExceptionRecord> findByStatusOrderByCreateTimeDesc(String status);
}
