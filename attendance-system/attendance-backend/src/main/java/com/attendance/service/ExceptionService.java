package com.attendance.service;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.ExceptionRequest;
import com.attendance.entity.ExceptionRecord;
import java.util.List;

public interface ExceptionService {

    Result<ExceptionRecord> create(ExceptionRequest request);

    Result<ExceptionRecord> update(Long id, ExceptionRecord record);

    Result<Void> delete(Long id);

    Result<ExceptionRecord> getById(Long id);

    Result<List<ExceptionRecord>> getByEmployeeId(Long employeeId);

    Result<PageResult<ExceptionRecord>> getByEmployeeIdPage(Long employeeId, Integer pageNum, Integer pageSize);

    Result<ExceptionRecord> approve(Long id, Long approverId, String status, String remark);
}
