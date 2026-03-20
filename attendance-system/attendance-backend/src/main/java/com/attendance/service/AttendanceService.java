package com.attendance.service;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.AttendanceRecord;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    Result<CheckinResponse> checkin(CheckinRequest request);

    Result<CheckinResponse> checkout(CheckinRequest request);

    Result<AttendanceRecordDTO> getTodayRecord(Long employeeId);

    Result<List<AttendanceRecordDTO>> getHistory(Long employeeId, String month);

    Result<PageResult<AttendanceRecordDTO>> getHistoryPage(Long employeeId, String month, Integer pageNum, Integer pageSize);

    Result<AttendanceStatsDTO> getStats(Long employeeId, String month);

    Result<AttendanceRecord> updateRecord(Long id, AttendanceRecord record);

    Result<Void> deleteRecord(Long id);

    Result<AttendanceRecordDTO> getRecordById(Long id);
}
