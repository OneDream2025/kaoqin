package com.attendance.controller;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.ExceptionRequest;
import com.attendance.entity.ExceptionRecord;
import com.attendance.service.ExceptionService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/exception")
@lombok.RequiredArgsConstructor
public class ExceptionController {

    private final ExceptionService exceptionService;

    @PostMapping
    public Result<ExceptionRecord> create(@Valid @RequestBody ExceptionRequest request) {
        return exceptionService.create(request);
    }

    @PutMapping("/{id}")
    public Result<ExceptionRecord> update(@PathVariable Long id, @RequestBody ExceptionRecord record) {
        return exceptionService.update(id, record);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return exceptionService.delete(id);
    }

    @GetMapping("/{id}")
    public Result<ExceptionRecord> getById(@PathVariable Long id) {
        return exceptionService.getById(id);
    }

    @GetMapping("/list")
    public Result<List<ExceptionRecord>> getByEmployeeId(@RequestParam Long employeeId) {
        return exceptionService.getByEmployeeId(employeeId);
    }

    @GetMapping("/page")
    public Result<PageResult<ExceptionRecord>> getByEmployeeIdPage(
            @RequestParam Long employeeId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return exceptionService.getByEmployeeIdPage(employeeId, pageNum, pageSize);
    }

    @PostMapping("/approve/{id}")
    public Result<ExceptionRecord> approve(
            @PathVariable Long id,
            @RequestParam Long approverId,
            @RequestParam String status,
            @RequestParam(required = false) String remark) {
        return exceptionService.approve(id, approverId, status, remark);
    }
}
