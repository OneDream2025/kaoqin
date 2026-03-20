package com.attendance.service;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.LeaveApplication;
import java.util.List;

public interface LeaveService {

    Result<LeaveApplicationDTO> apply(LeaveRequest request);

    Result<Void> cancel(Long id, Long employeeId);

    Result<LeaveApplicationDTO> getById(Long id);

    Result<List<LeaveApplicationDTO>> getByEmployeeId(Long employeeId);

    Result<PageResult<LeaveApplicationDTO>> getByEmployeeIdPage(Long employeeId, Integer pageNum, Integer pageSize);

    Result<LeaveApplication> approve(Long id, Long approverId, String status, String remark);

    Result<LeaveBalanceDTO> getBalance(Long employeeId);
}
