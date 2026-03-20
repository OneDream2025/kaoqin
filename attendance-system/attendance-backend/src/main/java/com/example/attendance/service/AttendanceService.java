package com.example.attendance.service;

import com.example.attendance.dto.AttendanceStatsDTO;
import com.example.attendance.dto.CheckinRequest;
import com.example.attendance.entity.AttendanceException;
import com.example.attendance.entity.AttendanceRecord;
import com.example.attendance.entity.Employee;
import com.example.attendance.repository.AttendanceExceptionRepository;
import com.example.attendance.repository.AttendanceRecordRepository;
import com.example.attendance.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {
    
    @Autowired
    private AttendanceRecordRepository attendanceRecordRepository;
    
    @Autowired
    private AttendanceExceptionRepository attendanceExceptionRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Value("${attendance.work-start-time:09:00}")
    private String workStartTime;
    
    @Value("${attendance.work-end-time:18:00}")
    private String workEndTime;
    
    @Value("${attendance.company-latitude:39.9042}")
    private Double companyLatitude;
    
    @Value("${attendance.company-longitude:116.4074}")
    private Double companyLongitude;
    
    @Value("${attendance.allowed-distance:1000.0}")
    private Double allowedDistance;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Transactional
    public AttendanceRecord checkin(CheckinRequest request) {
        Long employeeId = request.getEmployeeId();
        LocalDate today = LocalDate.now();
        
        Optional<AttendanceRecord> existingRecord = 
                attendanceRecordRepository.findByEmployeeIdAndCheckinDate(employeeId, today);
        
        if (existingRecord.isPresent() && existingRecord.get().getCheckinTime() != null) {
            throw new RuntimeException("Already checked in today");
        }
        
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        
        if (!isValidLocation(request.getLatitude(), request.getLongitude())) {
            throw new RuntimeException("Check-in location is outside the allowed range");
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalTime workStart = LocalTime.parse(workStartTime);
        
        AttendanceRecord record = existingRecord.orElse(new AttendanceRecord());
        record.setEmployeeId(employeeId);
        record.setCheckinDate(today);
        record.setCheckinTime(now);
        record.setCheckinMethod(request.getCheckinMethod());
        record.setCheckinLocation(request.getLocation());
        
        if (now.toLocalTime().isAfter(workStart)) {
            record.setStatus("late");
            createAttendanceException(employeeId, today, "late", "Late arrival");
        } else {
            record.setStatus("normal");
        }
        
        return attendanceRecordRepository.save(record);
    }
    
    @Transactional
    public AttendanceRecord checkout(CheckinRequest request) {
        Long employeeId = request.getEmployeeId();
        LocalDate today = LocalDate.now();
        
        AttendanceRecord record = attendanceRecordRepository
                .findByEmployeeIdAndCheckinDate(employeeId, today)
                .orElseThrow(() -> new RuntimeException("No check-in record found for today"));
        
        if (record.getCheckoutTime() != null) {
            throw new RuntimeException("Already checked out today");
        }
        
        if (!isValidLocation(request.getLatitude(), request.getLongitude())) {
            throw new RuntimeException("Check-out location is outside the allowed range");
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalTime workEnd = LocalTime.parse(workEndTime);
        
        record.setCheckoutTime(now);
        record.setCheckoutMethod(request.getCheckinMethod());
        record.setCheckoutLocation(request.getLocation());
        
        Duration workDuration = Duration.between(record.getCheckinTime(), now);
        long workHours = workDuration.toHours();
        record.setWorkHours((int) workHours);
        
        if (now.toLocalTime().isBefore(workEnd)) {
            record.setStatus("early_leave");
            createAttendanceException(employeeId, today, "early_leave", "Early departure");
        } else if ("late".equals(record.getStatus())) {
            record.setStatus("late");
        } else {
            record.setStatus("normal");
        }
        
        return attendanceRecordRepository.save(record);
    }
    
    public AttendanceRecord getTodayRecord(Long employeeId) {
        LocalDate today = LocalDate.now();
        return attendanceRecordRepository
                .findByEmployeeIdAndCheckinDate(employeeId, today)
                .orElse(null);
    }
    
    public List<AttendanceRecord> getHistory(Long employeeId) {
        return attendanceRecordRepository.findByEmployeeIdOrderByCheckinDateDesc(employeeId);
    }
    
    public List<AttendanceRecord> getHistoryByMonth(Long employeeId, String month) {
        LocalDate startDate = LocalDate.parse(month + "-01", DATE_FORMATTER);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        return attendanceRecordRepository.findByEmployeeIdAndCheckinDateBetween(
                employeeId, startDate, endDate);
    }
    
    public AttendanceStatsDTO getStats(Long employeeId, String month) {
        List<AttendanceRecord> records = getHistoryByMonth(employeeId, month);
        AttendanceStatsDTO stats = new AttendanceStatsDTO();
        
        for (AttendanceRecord record : records) {
            switch (record.getStatus()) {
                case "normal":
                    stats.setNormalDays(stats.getNormalDays() + 1);
                    break;
                case "late":
                    stats.setLateDays(stats.getLateDays() + 1);
                    break;
                case "early_leave":
                    stats.setEarlyDays(stats.getEarlyDays() + 1);
                    break;
                case "leave":
                    stats.setLeaveDays(stats.getLeaveDays() + 1);
                    break;
                case "absent":
                    stats.setAbsentDays(stats.getAbsentDays() + 1);
                    break;
            }
        }
        
        return stats;
    }
    
    public List<AttendanceException> getExceptionList(Long employeeId) {
        return attendanceExceptionRepository.findByEmployeeIdOrderByExceptionDateDesc(employeeId);
    }
    
    @Transactional
    public AttendanceException addException(AttendanceException exception) {
        return attendanceExceptionRepository.save(exception);
    }
    
    @Transactional
    public AttendanceException updateException(Long id, AttendanceException exception) {
        AttendanceException existing = attendanceExceptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exception record not found"));
        
        existing.setExceptionType(exception.getExceptionType());
        existing.setDescription(exception.getDescription());
        existing.setStatus(exception.getStatus());
        existing.setProcessRemark(exception.getProcessRemark());
        
        return attendanceExceptionRepository.save(existing);
    }
    
    @Transactional
    public void deleteException(Long id) {
        attendanceExceptionRepository.deleteById(id);
    }
    
    private boolean isValidLocation(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return true;
        }
        
        double distance = calculateDistance(
                companyLatitude, companyLongitude,
                latitude, longitude);
        
        return distance <= allowedDistance;
    }
    
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000;
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
    
    private void createAttendanceException(Long employeeId, LocalDate date, String type, String description) {
        AttendanceException exception = new AttendanceException();
        exception.setEmployeeId(employeeId);
        exception.setExceptionDate(date);
        exception.setExceptionType(type);
        exception.setDescription(description);
        exception.setStatus("pending");
        attendanceExceptionRepository.save(exception);
    }
}
