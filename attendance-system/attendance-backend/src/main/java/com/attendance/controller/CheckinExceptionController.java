package com.attendance.controller;

import com.attendance.dto.CheckinExceptionApprovalRequest;
import com.attendance.dto.CheckinExceptionRequest;
import com.attendance.dto.CheckinExceptionUpdateRequest;
import com.attendance.entity.CheckinException;
import com.attendance.service.CheckinExceptionService;
import com.attendance.vo.CheckinExceptionVo;
import com.attendance.vo.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 异常打卡处理Controller
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Slf4j
@RestController
@RequestMapping("/api/exception")
public class CheckinExceptionController {

    @Autowired
    private CheckinExceptionService checkinExceptionService;

    /**
     * 创建异常打卡申请
     *
     * @param request 请求DTO
     * @return 结果
     */
    @PostMapping
    public Result<CheckinException> createException(@Valid @RequestBody CheckinExceptionRequest request) {
        log.info("创建异常打卡申请，员工ID：{}，类型：{}", request.getEmployeeId(), request.getExceptionType());
        CheckinException exception = checkinExceptionService.createException(request);
        return Result.success("申请提交成功", exception);
    }

    /**
     * 更新异常打卡申请
     *
     * @param request 请求DTO
     * @return 结果
     */
    @PutMapping
    public Result<CheckinException> updateException(@Valid @RequestBody CheckinExceptionUpdateRequest request) {
        log.info("更新异常打卡申请，ID：{}", request.getId());
        CheckinException exception = checkinExceptionService.updateException(request);
        return Result.success("更新成功", exception);
    }

    /**
     * 删除异常打卡申请
     *
     * @param id 记录ID
     * @param employeeId 员工ID
     * @return 结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteException(@PathVariable Long id, @RequestParam Long employeeId) {
        log.info("删除异常打卡申请，ID：{}，员工ID：{}", id, employeeId);
        checkinExceptionService.deleteException(id, employeeId);
        return Result.success();
    }

    /**
     * 审批异常打卡申请
     *
     * @param request 审批请求
     * @return 结果
     */
    @PostMapping("/approve")
    public Result<CheckinException> approveException(@Valid @RequestBody CheckinExceptionApprovalRequest request) {
        log.info("审批异常打卡申请，ID：{}，状态：{}", request.getId(), request.getStatus());
        CheckinException exception = checkinExceptionService.approveException(request);
        return Result.success("审批完成", exception);
    }

    /**
     * 获取员工的异常打卡记录
     *
     * @param employeeId 员工ID
     * @return 记录列表
     */
    @GetMapping("/employee/{employeeId}")
    public Result<List<CheckinExceptionVo>> getEmployeeExceptions(@PathVariable Long employeeId) {
        List<CheckinExceptionVo> list = checkinExceptionService.getEmployeeExceptions(employeeId);
        return Result.success(list);
    }

    /**
     * 获取异常打卡详情
     *
     * @param id 记录ID
     * @return 详情
     */
    @GetMapping("/{id}")
    public Result<CheckinExceptionVo> getExceptionDetail(@PathVariable Long id) {
        CheckinExceptionVo vo = checkinExceptionService.getExceptionDetail(id);
        return Result.success(vo);
    }

    /**
     * 获取所有异常打卡记录
     *
     * @param status 处理状态
     * @return 记录列表
     */
    @GetMapping("/list")
    public Result<List<CheckinExceptionVo>> getAllExceptions(@RequestParam(required = false) String status) {
        List<CheckinExceptionVo> list = checkinExceptionService.getAllExceptions(status);
        return Result.success(list);
    }
}
