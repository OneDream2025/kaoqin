package com.attendance.service.impl;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.ExceptionRequest;
import com.attendance.entity.ExceptionRecord;
import com.attendance.repository.ExceptionRecordRepository;
import com.attendance.service.ExceptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExceptionServiceImpl implements ExceptionService {

    private final ExceptionRecordRepository exceptionRecordRepository;

    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_APPROVED = "approved";
    private static final String STATUS_REJECTED = "rejected";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<ExceptionRecord> create(ExceptionRequest request) {
        ExceptionRecord record = new ExceptionRecord();
        record.setEmployeeId(request.getEmployeeId());
        record.setAttendanceId(request.getAttendanceId());
        record.setExceptionType(request.getExceptionType());
        record.setExceptionDate(parseDateTime(request.getExceptionDate()));
        record.setReason(request.getReason());
        record.setStatus(STATUS_PENDING);

        record = exceptionRecordRepository.save(record);
        return Result.success(record);
    }

    private LocalDateTime parseDateTime(String dateStr) {
        try {
            return LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (DateTimeParseException e) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay();
            } catch (DateTimeParseException ex) {
                log.error("Failed to parse date: {}", dateStr);
                return LocalDateTime.now();
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<ExceptionRecord> update(Long id, ExceptionRecord record) {
        Optional<ExceptionRecord> existingOpt = exceptionRecordRepository.findById(id);
        if (!existingOpt.isPresent()) {
            return Result.error("Exception record not found");
        }

        ExceptionRecord existing = existingOpt.get();
        if (record.getExceptionType() != null) {
            existing.setExceptionType(record.getExceptionType());
        }
        if (record.getReason() != null) {
            existing.setReason(record.getReason());
        }
        if (record.getStatus() != null) {
            existing.setStatus(record.getStatus());
        }

        return Result.success(exceptionRecordRepository.save(existing));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(Long id) {
        if (!exceptionRecordRepository.existsById(id)) {
            return Result.error("Exception record not found");
        }
        exceptionRecordRepository.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<ExceptionRecord> getById(Long id) {
        Optional<ExceptionRecord> recordOpt = exceptionRecordRepository.findById(id);
        if (!recordOpt.isPresent()) {
            return Result.error("Exception record not found");
        }
        return Result.success(recordOpt.get());
    }

    @Override
    public Result<List<ExceptionRecord>> getByEmployeeId(Long employeeId) {
        List<ExceptionRecord> records = exceptionRecordRepository
                .findByEmployeeIdOrderByCreateTimeDesc(employeeId);
        return Result.success(records);
    }

    @Override
    public Result<PageResult<ExceptionRecord>> getByEmployeeIdPage(Long employeeId, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
        Page<ExceptionRecord> page = exceptionRecordRepository
                .findByEmployeeIdOrderByCreateTimeDesc(employeeId, pageable);
        return Result.success(PageResult.of(page.getContent(), page.getTotalElements(), pageNum, pageSize));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<ExceptionRecord> approve(Long id, Long approverId, String status, String remark) {
        Optional<ExceptionRecord> recordOpt = exceptionRecordRepository.findById(id);
        if (!recordOpt.isPresent()) {
            return Result.error("Exception record not found");
        }

        ExceptionRecord record = recordOpt.get();
        if (!STATUS_PENDING.equals(record.getStatus())) {
            return Result.error("Record already processed");
        }

        record.setStatus(status);
        record.setApproverId(approverId);
        record.setApproveTime(LocalDateTime.now());
        record.setApproveRemark(remark);

        return Result.success(exceptionRecordRepository.save(record));
    }
}
