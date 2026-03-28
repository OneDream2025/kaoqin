package com.attendance.controller;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/checkin")
    public Result<AttendanceRecordDTO> checkin(@Valid @RequestBody CheckinRequest request) {
        return attendanceService.checkin(request);
    }

    @PostMapping("/checkout")
    public Result<AttendanceRecordDTO> checkout(@Valid @RequestBody CheckinRequest request) {
        return attendanceService.checkout(request);
    }

    @GetMapping("/today")
    public Result<AttendanceRecordDTO> getTodayRecord(@RequestParam Long employeeId) {
        return attendanceService.getTodayRecord(employeeId);
    }

    @GetMapping("/history")
    public Result<PageResult<AttendanceRecordDTO>> getHistory(
            @RequestParam Long employeeId,
            @RequestParam(required = false) String month,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(attendanceService.getRecords(employeeId, month, pageNum, pageSize));
    }

    @GetMapping("/stats")
    public Result<AttendanceStatsDTO> getStats(
            @RequestParam Long employeeId,
            @RequestParam(required = false) String month) {
        return attendanceService.getMonthlyStats(employeeId, month);
    }

    @GetMapping("/{id}")
    public Result<AttendanceRecordDTO> getById(@PathVariable Long id) {
        return attendanceService.getRecordById(id);
    }

    @PutMapping("/{id}")
    public Result<AttendanceRecordDTO> updateRecord(@PathVariable Long id, @RequestBody AttendanceRecordDTO record) {
        return attendanceService.updateRecord(id, record);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        return attendanceService.deleteRecord(id);
    }
}
