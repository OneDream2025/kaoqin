package com.attendance.controller;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.LeaveApplication;
import com.attendance.service.LeaveService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/leave")
@lombok.RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping("/apply")
    public Result<LeaveApplicationDTO> apply(@Valid @RequestBody LeaveRequest request) {
        return leaveService.apply(request);
    }

    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam Long employeeId) {
        return leaveService.cancel(id, employeeId);
    }

    @GetMapping("/{id}")
    public Result<LeaveApplicationDTO> getById(@PathVariable Long id) {
        return leaveService.getById(id);
    }

    @GetMapping("/list")
    public Result<List<LeaveApplicationDTO>> getByEmployeeId(@RequestParam Long employeeId) {
        return leaveService.getByEmployeeId(employeeId);
    }

    @GetMapping("/page")
    public Result<PageResult<LeaveApplicationDTO>> getByEmployeeIdPage(
            @RequestParam Long employeeId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return leaveService.getByEmployeeIdPage(employeeId, pageNum, pageSize);
    }

    @PostMapping("/approve/{id}")
    public Result<LeaveApplication> approve(
            @PathVariable Long id,
            @RequestParam Long approverId,
            @RequestParam String status,
            @RequestParam(required = false) String remark) {
        return leaveService.approve(id, approverId, status, remark);
    }

    @GetMapping("/balance")
    public Result<LeaveBalanceDTO> getBalance(@RequestParam Long employeeId) {
        return leaveService.getBalance(employeeId);
    }
}
