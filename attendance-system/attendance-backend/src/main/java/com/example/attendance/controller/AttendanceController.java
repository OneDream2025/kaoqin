package com.example.attendance.controller;

import com.example.attendance.common.Result;
import com.example.attendance.dto.AttendanceStatsDTO;
import com.example.attendance.dto.CheckinRequest;
import com.example.attendance.entity.AttendanceException;
import com.example.attendance.entity.AttendanceRecord;
import com.example.attendance.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    
    @Autowired
    private AttendanceService attendanceService;
    
    @PostMapping("/checkin")
    public Result<AttendanceRecord> checkin(@Valid @RequestBody CheckinRequest request) {
        AttendanceRecord record = attendanceService.checkin(request);
        return Result.success(record);
    }
    
    @PostMapping("/checkout")
    public Result<AttendanceRecord> checkout(@Valid @RequestBody CheckinRequest request) {
        AttendanceRecord record = attendanceService.checkout(request);
        return Result.success(record);
    }
    
    @GetMapping("/today/{employeeId}")
    public Result<AttendanceRecord> getTodayRecord(@PathVariable Long employeeId) {
        AttendanceRecord record = attendanceService.getTodayRecord(employeeId);
        return Result.success(record);
    }
    
    @GetMapping("/history/{employeeId}")
    public Result<List<AttendanceRecord>> getHistory(@PathVariable Long employeeId) {
        List<AttendanceRecord> history = attendanceService.getHistory(employeeId);
        return Result.success(history);
    }
    
    @GetMapping("/history/{employeeId}/month/{month}")
    public Result<List<AttendanceRecord>> getHistoryByMonth(
            @PathVariable Long employeeId,
            @PathVariable String month) {
        List<AttendanceRecord> history = attendanceService.getHistoryByMonth(employeeId, month);
        return Result.success(history);
    }
    
    @GetMapping("/stats/{employeeId}/month/{month}")
    public Result<AttendanceStatsDTO> getStats(
            @PathVariable Long employeeId,
            @PathVariable String month) {
        AttendanceStatsDTO stats = attendanceService.getStats(employeeId, month);
        return Result.success(stats);
    }
    
    @GetMapping("/exceptions/{employeeId}")
    public Result<List<AttendanceException>> getExceptionList(@PathVariable Long employeeId) {
        List<AttendanceException> exceptions = attendanceService.getExceptionList(employeeId);
        return Result.success(exceptions);
    }
    
    @PostMapping("/exceptions")
    public Result<AttendanceException> addException(@Valid @RequestBody AttendanceException exception) {
        AttendanceException saved = attendanceService.addException(exception);
        return Result.success(saved);
    }
    
    @PutMapping("/exceptions/{id}")
    public Result<AttendanceException> updateException(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceException exception) {
        AttendanceException updated = attendanceService.updateException(id, exception);
        return Result.success(updated);
    }
    
    @DeleteMapping("/exceptions/{id}")
    public Result<Void> deleteException(@PathVariable Long id) {
        attendanceService.deleteException(id);
        return Result.success();
    }
}
