package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.service.AttendanceService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/attendance")
@lombok.RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/checkin")
    public Result<CheckinResponse> checkin(@Valid @RequestBody CheckinRequest request) {
        return attendanceService.checkin(request);
    }

    @PostMapping("/checkout")
    public Result<CheckinResponse> checkout(@Valid @RequestBody CheckinRequest request) {
        return attendanceService.checkout(request);
    }

    @GetMapping("/today")
    public Result<AttendanceRecordDTO> getTodayRecord(@RequestParam Long employeeId) {
        return attendanceService.getTodayRecord(employeeId);
    }

    @GetMapping("/history")
    public Result<?> getHistory(
            @RequestParam Long employeeId,
            @RequestParam(required = false) String month,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false, defaultValue = "false") Boolean paged) {
        if (Boolean.TRUE.equals(paged)) {
            return attendanceService.getHistoryPage(employeeId, month, pageNum, pageSize);
        }
        return attendanceService.getHistory(employeeId, month);
    }

    @GetMapping("/stats")
    public Result<AttendanceStatsDTO> getStats(
            @RequestParam Long employeeId,
            @RequestParam(required = false) String month) {
        return attendanceService.getStats(employeeId, month);
    }

    @GetMapping("/{id}")
    public Result<AttendanceRecordDTO> getById(@PathVariable Long id) {
        return attendanceService.getRecordById(id);
    }

    @PutMapping("/{id}")
    public Result<?> updateRecord(@PathVariable Long id, @RequestBody AttendanceRecordDTO record) {
        return attendanceService.updateRecord(id, convertToEntity(record));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        return attendanceService.deleteRecord(id);
    }

    private com.attendance.entity.AttendanceRecord convertToEntity(AttendanceRecordDTO dto) {
        com.attendance.entity.AttendanceRecord record = new com.attendance.entity.AttendanceRecord();
        record.setCheckinTime(dto.getCheckinTime());
        record.setCheckoutTime(dto.getCheckoutTime());
        record.setCheckinStatus(dto.getCheckinStatus());
        record.setCheckoutStatus(dto.getCheckoutStatus());
        record.setRemark(dto.getRemark());
        return record;
    }
}
