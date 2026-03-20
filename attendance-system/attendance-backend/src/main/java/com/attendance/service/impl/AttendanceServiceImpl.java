package com.attendance.service.impl;

import cn.hutool.core.util.StrUtil;
import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.AttendanceRecord;
import com.attendance.entity.Employee;
import com.attendance.repository.AttendanceRecordRepository;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.LeaveApplicationRepository;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveApplicationRepository leaveApplicationRepository;

    @Value("${attendance.work-start-time:09:00:00}")
    private String workStartTime;

    @Value("${attendance.work-end-time:18:00:00}")
    private String workEndTime;

    @Value("${attendance.company-location.latitude:39.9042}")
    private Double companyLatitude;

    @Value("${attendance.company-location.longitude:116.4074}")
    private Double companyLongitude;

    @Value("${attendance.company-location.radius:500}")
    private Integer companyRadius;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<AttendanceRecordDTO> checkin(CheckinRequest request) {
        Optional<Employee> employeeOpt = employeeRepository.findById(request.getEmployeeId());
        if (!employeeOpt.isPresent()) {
            return Result.error("Employee not found");
        }

        LocalDate today = LocalDate.now();
        Optional<AttendanceRecord> existingOpt = attendanceRecordRepository
                .findByEmployeeIdAndAttendanceDate(request.getEmployeeId(), today);

        if (existingOpt.isPresent() && existingOpt.get().getCheckinTime() != null) {
            return Result.error("Already checked in today");
        }

        if (!validateLocation(request.getLatitude(), request.getLongitude())) {
            return Result.error("Location validation failed");
        }

        LocalTime now = LocalTime.now();
        LocalTime workStart = LocalTime.parse(workStartTime);
        String status = now.isAfter(workStart) ? "late" : "normal";

        AttendanceRecord record;
        if (existingOpt.isPresent()) {
            record = existingOpt.get();
        } else {
            record = new AttendanceRecord();
            record.setEmployeeId(request.getEmployeeId());
            record.setAttendanceDate(today);
        }

        record.setCheckinTime(now);
        record.setCheckinMethod(request.getMethod());
        record.setCheckinLocation(request.getLocation());
        record.setCheckinStatus(status);

        AttendanceRecord saved = attendanceRecordRepository.save(record);
        return Result.success(convertToDTO(saved));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<AttendanceRecordDTO> checkout(CheckinRequest request) {
        Optional<Employee> employeeOpt = employeeRepository.findById(request.getEmployeeId());
        if (!employeeOpt.isPresent()) {
            return Result.error("Employee not found");
        }

        LocalDate today = LocalDate.now();
        Optional<AttendanceRecord> existingOpt = attendanceRecordRepository
                .findByEmployeeIdAndAttendanceDate(request.getEmployeeId(), today);

        if (!existingOpt.isPresent() || existingOpt.get().getCheckinTime() == null) {
            return Result.error("Please check in first");
        }

        if (existingOpt.get().getCheckoutTime() != null) {
            return Result.error("Already checked out today");
        }

        if (!validateLocation(request.getLatitude(), request.getLongitude())) {
            return Result.error("Location validation failed");
        }

        AttendanceRecord record = existingOpt.get();
        LocalTime now = LocalTime.now();
        LocalTime workEnd = LocalTime.parse(workEndTime);

        record.setCheckoutTime(now);
        record.setCheckoutMethod(request.getMethod());
        record.setCheckoutLocation(request.getLocation());

        String status = record.getCheckinStatus();
        if (now.isBefore(workEnd)) {
            status = "early";
        } else if ("normal".equals(status)) {
            status = "normal";
        }
        record.setCheckoutStatus(status);

        Duration duration = Duration.between(record.getCheckinTime(), now);
        record.setWorkDuration((int) duration.toMinutes());

        AttendanceRecord saved = attendanceRecordRepository.save(record);
        return Result.success(convertToDTO(saved));
    }

    @Override
    public Result<AttendanceRecordDTO> getTodayRecord(Long employeeId) {
        LocalDate today = LocalDate.now();
        Optional<AttendanceRecord> recordOpt = attendanceRecordRepository
                .findByEmployeeIdAndAttendanceDate(employeeId, today);
        if (!recordOpt.isPresent()) {
            return Result.success(null);
        }
        return Result.success(convertToDTO(recordOpt.get()));
    }

    @Override
    public Result<AttendanceStatsDTO> getMonthlyStats(Long employeeId, String month) {
        YearMonth yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<AttendanceRecord> records = attendanceRecordRepository
                .findByEmployeeIdAndDateRange(employeeId, startDate, endDate);

        int normalDays = 0;
        int lateDays = 0;
        int earlyDays = 0;
        int absentDays = 0;
        int leaveDays = 0;

        for (AttendanceRecord record : records) {
            String status = record.getCheckinStatus();
            if ("normal".equals(status)) {
                normalDays++;
            } else if ("late".equals(status)) {
                lateDays++;
            }
            if ("early".equals(record.getCheckoutStatus())) {
                earlyDays++;
            }
        }

        Integer leaveCount = leaveApplicationRepository.countByEmployeeIdAndDateRange(employeeId, startDate, endDate);
        leaveDays = leaveCount != null ? leaveCount : 0;

        AttendanceStatsDTO stats = new AttendanceStatsDTO();
        stats.setNormalDays(normalDays);
        stats.setLateDays(lateDays);
        stats.setEarlyDays(earlyDays);
        stats.setAbsentDays(absentDays);
        stats.setLeaveDays(leaveDays);
        stats.setTotalDays(normalDays + lateDays);

        return Result.success(stats);
    }

    @Override
    public PageResult<AttendanceRecordDTO> getRecords(Long employeeId, String month, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);

        Page<AttendanceRecord> recordsPage;
        if (StrUtil.isNotBlank(month)) {
            YearMonth yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
            LocalDate startDate = yearMonth.atDay(1);
            LocalDate endDate = yearMonth.atEndOfMonth();
            recordsPage = attendanceRecordRepository
                    .findByEmployeeIdAndDateRange(employeeId, startDate, endDate, pageable);
        } else {
            recordsPage = attendanceRecordRepository.findByEmployeeIdOrderByAttendanceDateDesc(employeeId, pageable);
        }

        List<AttendanceRecordDTO> dtos = recordsPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return PageResult.of(dtos, recordsPage.getTotalElements(), page, size);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<AttendanceRecordDTO> updateRecord(Long id, AttendanceRecordDTO dto) {
        Optional<AttendanceRecord> recordOpt = attendanceRecordRepository.findById(id);
        if (!recordOpt.isPresent()) {
            return Result.error("Record not found");
        }

        AttendanceRecord existing = recordOpt.get();
        if (dto.getCheckinTime() != null) {
            existing.setCheckinTime(dto.getCheckinTime());
        }
        if (dto.getCheckoutTime() != null) {
            existing.setCheckoutTime(dto.getCheckoutTime());
        }
        if (dto.getCheckinStatus() != null) {
            existing.setCheckinStatus(dto.getCheckinStatus());
        }
        if (dto.getCheckoutStatus() != null) {
            existing.setCheckoutStatus(dto.getCheckoutStatus());
        }

        if (existing.getCheckinTime() != null && existing.getCheckoutTime() != null) {
            Duration duration = Duration.between(existing.getCheckinTime(), existing.getCheckoutTime());
            existing.setWorkDuration((int) duration.toMinutes());
        }

        return Result.success(convertToDTO(attendanceRecordRepository.save(existing)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteRecord(Long id) {
        if (!attendanceRecordRepository.existsById(id)) {
            return Result.error("Record not found");
        }
        attendanceRecordRepository.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<AttendanceRecordDTO> getRecordById(Long id) {
        Optional<AttendanceRecord> recordOpt = attendanceRecordRepository.findById(id);
        if (!recordOpt.isPresent()) {
            return Result.error("Record not found");
        }
        return Result.success(convertToDTO(recordOpt.get()));
    }

    private boolean validateLocation(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return true;
        }

        double distance = calculateDistance(latitude, longitude, companyLatitude, companyLongitude);
        return distance <= companyRadius;
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double earthRadius = 6371000;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return earthRadius * c;
    }

    private AttendanceRecordDTO convertToDTO(AttendanceRecord record) {
        AttendanceRecordDTO dto = new AttendanceRecordDTO();
        dto.setId(record.getId());
        dto.setEmployeeId(record.getEmployeeId());
        dto.setAttendanceDate(record.getAttendanceDate());
        dto.setCheckinTime(record.getCheckinTime());
        dto.setCheckoutTime(record.getCheckoutTime());
        dto.setCheckinMethod(record.getCheckinMethod());
        dto.setCheckoutMethod(record.getCheckoutMethod());
        dto.setCheckinLocation(record.getCheckinLocation());
        dto.setCheckoutLocation(record.getCheckoutLocation());
        dto.setCheckinStatus(record.getCheckinStatus());
        dto.setCheckoutStatus(record.getCheckoutStatus());
        dto.setWorkDuration(record.getWorkDuration());
        return dto;
    }
}
