package com.attendance.service.impl;

import cn.hutool.core.util.StrUtil;
import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.AttendanceRecord;
import com.attendance.entity.Employee;
import com.attendance.entity.LeaveApplication;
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
    private Double companyRadius;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<CheckinResponse> checkin(CheckinRequest request) {
        Long employeeId = request.getEmployeeId();
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (!employeeOpt.isPresent()) {
            return Result.error("Employee not found");
        }

        if (!validateLocation(request.getLatitude(), request.getLongitude())) {
            return Result.error("Outside valid check-in range");
        }

        if (!validateCheckinMethod(request)) {
            return Result.error("Verification failed, please try again");
        }

        Optional<AttendanceRecord> existingRecord = attendanceRecordRepository
                .findByEmployeeIdAndAttendanceDate(employeeId, today);

        if (existingRecord.isPresent() && existingRecord.get().getCheckinTime() != null) {
            return Result.error("You have already checked in today");
        }

        AttendanceRecord record = existingRecord.orElse(new AttendanceRecord());
        record.setEmployeeId(employeeId);
        record.setAttendanceDate(today);
        record.setCheckinTime(now);
        record.setCheckinMethod(request.getMethod());
        record.setCheckinLocation(request.getLocation());
        record.setCheckinLatitude(request.getLatitude());
        record.setCheckinLongitude(request.getLongitude());

        LocalTime workStart = LocalTime.parse(workStartTime);
        String checkinStatus = now.isAfter(workStart) ? "late" : "normal";
        record.setCheckinStatus(checkinStatus);

        record = attendanceRecordRepository.save(record);

        CheckinResponse response = new CheckinResponse();
        response.setId(record.getId());
        response.setCheckinTime(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        response.setCheckinStatus(checkinStatus);
        response.setCheckinMethod(request.getMethod());
        response.setIsLate("late".equals(checkinStatus));
        response.setMessage("late".equals(checkinStatus) ? "You are late, but check-in completed successfully" : "Check-in successful");

        return Result.success(response);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<CheckinResponse> checkout(CheckinRequest request) {
        Long employeeId = request.getEmployeeId();
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (!employeeOpt.isPresent()) {
            return Result.error("Employee not found");
        }

        if (!validateLocation(request.getLatitude(), request.getLongitude())) {
            return Result.error("Outside valid check-out range");
        }

        Optional<AttendanceRecord> recordOpt = attendanceRecordRepository
                .findByEmployeeIdAndAttendanceDate(employeeId, today);

        if (!recordOpt.isPresent() || recordOpt.get().getCheckinTime() == null) {
            return Result.error("You have not checked in yet");
        }

        AttendanceRecord record = recordOpt.get();

        if (record.getCheckoutTime() != null) {
            return Result.error("You have already checked out today");
        }

        record.setCheckoutTime(now);
        record.setCheckoutMethod(request.getMethod());
        record.setCheckoutLocation(request.getLocation());
        record.setCheckoutLatitude(request.getLatitude());
        record.setCheckoutLongitude(request.getLongitude());

        LocalTime workEnd = LocalTime.parse(workEndTime);
        String checkoutStatus = now.isBefore(workEnd) ? "early" : "normal";
        record.setCheckoutStatus(checkoutStatus);

        if (record.getCheckinTime() != null && record.getCheckoutTime() != null) {
            Duration duration = Duration.between(record.getCheckinTime(), record.getCheckoutTime());
            record.setWorkDuration((int) duration.toMinutes());
        }

        record = attendanceRecordRepository.save(record);

        CheckinResponse response = new CheckinResponse();
        response.setId(record.getId());
        response.setCheckinTime(record.getCheckinTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        response.setCheckoutTime(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        response.setCheckinStatus(record.getCheckinStatus());
        response.setCheckoutStatus(checkoutStatus);
        response.setCheckoutMethod(request.getMethod());
        response.setIsEarly("early".equals(checkoutStatus));
        response.setWorkDuration(record.getWorkDuration());
        response.setMessage("early".equals(checkoutStatus) ? "You are leaving early, but check-out completed successfully" : "Check-out successful");

        return Result.success(response);
    }

    @Override
    public Result<AttendanceRecordDTO> getTodayRecord(Long employeeId) {
        LocalDate today = LocalDate.now();
        Optional<AttendanceRecord> recordOpt = attendanceRecordRepository
                .findByEmployeeIdAndAttendanceDate(employeeId, today);

        if (!recordOpt.isPresent()) {
            AttendanceRecordDTO dto = new AttendanceRecordDTO();
            dto.setEmployeeId(employeeId);
            dto.setAttendanceDate(today);
            dto.setCheckinStatus("not_checked");
            dto.setCheckoutStatus("not_checked");
            return Result.success(dto);
        }

        return Result.success(convertToDTO(recordOpt.get()));
    }

    @Override
    public Result<List<AttendanceRecordDTO>> getHistory(Long employeeId, String month) {
        LocalDate startDate;
        LocalDate endDate;

        if (StrUtil.isNotBlank(month)) {
            YearMonth yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
            startDate = yearMonth.atDay(1);
            endDate = yearMonth.atEndOfMonth();
        } else {
            YearMonth currentMonth = YearMonth.now();
            startDate = currentMonth.atDay(1);
            endDate = currentMonth.atEndOfMonth();
        }

        List<AttendanceRecord> records = attendanceRecordRepository
                .findByEmployeeIdAndDateRange(employeeId, startDate, endDate);

        List<AttendanceRecordDTO> dtoList = records.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return Result.success(dtoList);
    }

    @Override
    public Result<PageResult<AttendanceRecordDTO>> getHistoryPage(Long employeeId, String month, Integer pageNum, Integer pageSize) {
        LocalDate startDate;
        LocalDate endDate;

        if (StrUtil.isNotBlank(month)) {
            YearMonth yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
            startDate = yearMonth.atDay(1);
            endDate = yearMonth.atEndOfMonth();
        } else {
            YearMonth currentMonth = YearMonth.now();
            startDate = currentMonth.atDay(1);
            endDate = currentMonth.atEndOfMonth();
        }

        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
        Page<AttendanceRecord> page = attendanceRecordRepository
                .findByEmployeeIdAndDateRange(employeeId, startDate, endDate, pageable);

        List<AttendanceRecordDTO> dtoList = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return Result.success(PageResult.of(dtoList, page.getTotalElements(), pageNum, pageSize));
    }

    @Override
    public Result<AttendanceStatsDTO> getStats(Long employeeId, String month) {
        LocalDate startDate;
        LocalDate endDate;

        if (StrUtil.isNotBlank(month)) {
            YearMonth yearMonth = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
            startDate = yearMonth.atDay(1);
            endDate = yearMonth.atEndOfMonth();
        } else {
            YearMonth currentMonth = YearMonth.now();
            startDate = currentMonth.atDay(1);
            endDate = currentMonth.atEndOfMonth();
        }

        Integer normalDays = attendanceRecordRepository
                .countByEmployeeIdAndDateRangeAndCheckinStatus(employeeId, startDate, endDate, "normal");
        Integer lateDays = attendanceRecordRepository
                .countByEmployeeIdAndDateRangeAndCheckinStatus(employeeId, startDate, endDate, "late");
        Integer earlyDays = attendanceRecordRepository
                .countByEmployeeIdAndDateRangeAndCheckoutStatus(employeeId, startDate, endDate, "early");

        Integer leaveDays = leaveApplicationRepository
                .countApprovedLeaveByEmployeeIdAndDateRange(employeeId, startDate, endDate);

        AttendanceStatsDTO stats = new AttendanceStatsDTO();
        stats.setNormalDays(normalDays != null ? normalDays : 0);
        stats.setLateDays(lateDays != null ? lateDays : 0);
        stats.setEarlyDays(earlyDays != null ? earlyDays : 0);
        stats.setLeaveDays(leaveDays != null ? leaveDays : 0);
        stats.setAbsentDays(0);
        stats.setTotalDays(stats.getNormalDays() + stats.getLateDays() + stats.getEarlyDays());

        return Result.success(stats);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<AttendanceRecord> updateRecord(Long id, AttendanceRecord record) {
        Optional<AttendanceRecord> existingOpt = attendanceRecordRepository.findById(id);
        if (!existingOpt.isPresent()) {
            return Result.error("Attendance record not found");
        }

        AttendanceRecord existing = existingOpt.get();
        if (record.getCheckinTime() != null) {
            existing.setCheckinTime(record.getCheckinTime());
        }
        if (record.getCheckoutTime() != null) {
            existing.setCheckoutTime(record.getCheckoutTime());
        }
        if (record.getCheckinStatus() != null) {
            existing.setCheckinStatus(record.getCheckinStatus());
        }
        if (record.getCheckoutStatus() != null) {
            existing.setCheckoutStatus(record.getCheckoutStatus());
        }
        if (record.getRemark() != null) {
            existing.setRemark(record.getRemark());
        }

        if (existing.getCheckinTime() != null && existing.getCheckoutTime() != null) {
            Duration duration = Duration.between(existing.getCheckinTime(), existing.getCheckoutTime());
            existing.setWorkDuration((int) duration.toMinutes());
        }

        return Result.success(attendanceRecordRepository.save(existing));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteRecord(Long id) {
        if (!attendanceRecordRepository.existsById(id)) {
            return Result.error("Attendance record not found");
        }
        attendanceRecordRepository.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<AttendanceRecordDTO> getRecordById(Long id) {
        Optional<AttendanceRecord> recordOpt = attendanceRecordRepository.findById(id);
        if (!recordOpt.isPresent()) {
            return Result.error("Attendance record not found");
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

    private boolean validateCheckinMethod(CheckinRequest request) {
        String method = request.getMethod();
        switch (method) {
            case "face":
                return StrUtil.isNotBlank(request.getFaceData());
            case "fingerprint":
                return StrUtil.isNotBlank(request.getFingerprintData());
            case "qrcode":
                return StrUtil.isNotBlank(request.getQrcodeData());
            case "gps":
                return request.getLatitude() != null && request.getLongitude() != null;
            default:
                return false;
        }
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
        dto.setRemark(record.getRemark());

        employeeRepository.findById(record.getEmployeeId())
                .ifPresent(emp -> dto.setEmployeeName(emp.getName()));

        String statusText = "Normal";
        if ("late".equals(record.getCheckinStatus())) {
            statusText = "Late";
        } else if ("early".equals(record.getCheckoutStatus())) {
            statusText = "Early leave";
        }
        dto.setStatusText(statusText);

        return dto;
    }
}
