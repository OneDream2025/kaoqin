package com.attendance.service;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.AttendanceRecord;

public interface AttendanceService {

    Result<AttendanceRecordDTO> checkin(CheckinRequest request);

    Result<AttendanceRecordDTO> checkout(CheckinRequest request);

    Result<AttendanceRecordDTO> getTodayRecord(Long employeeId);

    Result<AttendanceStatsDTO> getMonthlyStats(Long employeeId, String month);

    PageResult<AttendanceRecordDTO> getRecords(Long employeeId, String month, int page, int size);

    Result<AttendanceRecordDTO> updateRecord(Long id, AttendanceRecordDTO dto);

    Result<Void> deleteRecord(Long id);

    Result<AttendanceRecordDTO> getRecordById(Long id);
}
