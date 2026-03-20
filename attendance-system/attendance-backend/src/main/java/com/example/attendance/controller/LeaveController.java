package com.example.attendance.controller;

import com.example.attendance.common.Result;
import com.example.attendance.dto.LeaveApplicationDTO;
import com.example.attendance.entity.LeaveApplication;
import com.example.attendance.entity.LeaveBalance;
import com.example.attendance.service.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {
    
    @Autowired
    private LeaveService leaveService;
    
    @GetMapping("/balance/{employeeId}")
    public Result<LeaveBalance> getLeaveBalance(@PathVariable Long employeeId) {
        LeaveBalance balance = leaveService.getLeaveBalance(employeeId);
        return Result.success(balance);
    }
    
    @PostMapping("/apply")
    public Result<LeaveApplication> applyLeave(@Valid @RequestBody LeaveApplicationDTO dto) {
        LeaveApplication application = leaveService.applyLeave(dto);
        return Result.success(application);
    }
    
    @GetMapping("/applications/{employeeId}")
    public Result<List<LeaveApplication>> getLeaveApplications(@PathVariable Long employeeId) {
        List<LeaveApplication> applications = leaveService.getLeaveApplications(employeeId);
        return Result.success(applications);
    }
    
    @PostMapping("/cancel/{applicationId}")
    public Result<Void> cancelApplication(@PathVariable Long applicationId) {
        leaveService.cancelApplication(applicationId);
        return Result.success();
    }
    
    @PostMapping("/approve/{applicationId}")
    public Result<LeaveApplication> approveApplication(
            @PathVariable Long applicationId,
            @RequestParam String status,
            @RequestParam(required = false) String remark,
            @RequestParam(required = false) Long approverId) {
        LeaveApplication application = leaveService.approveApplication(applicationId, status, remark, approverId);
        return Result.success(application);
    }
}
