package com.attendance.controller;

import com.attendance.dto.CheckinHistoryQueryRequest;
import com.attendance.dto.CheckinRequest;
import com.attendance.entity.CheckinRecord;
import com.attendance.service.CheckinRecordService;
import com.attendance.vo.CheckinRecordVo;
import com.attendance.vo.CheckinStatusVo;
import com.attendance.vo.PageResult;
import com.attendance.vo.Result;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 打卡Controller
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Slf4j
@RestController
@RequestMapping("/api/checkin")
public class CheckinController {

    @Autowired
    private CheckinRecordService checkinRecordService;

    /**
     * 上班打卡
     *
     * @param request 打卡请求
     * @return 打卡结果
     */
    @PostMapping("/in")
    public Result<CheckinRecord> checkin(@Valid @RequestBody CheckinRequest request) {
        log.info("上班打卡请求，员工ID：{}，方式：{}", request.getEmployeeId(), request.getMethod());
        CheckinRecord record = checkinRecordService.checkin(request);
        return Result.success("上班打卡成功", record);
    }

    /**
     * 下班打卡
     *
     * @param request 打卡请求
     * @return 打卡结果
     */
    @PostMapping("/out")
    public Result<CheckinRecord> checkout(@Valid @RequestBody CheckinRequest request) {
        log.info("下班打卡请求，员工ID：{}，方式：{}", request.getEmployeeId(), request.getMethod());
        CheckinRecord record = checkinRecordService.checkout(request);
        return Result.success("下班打卡成功", record);
    }

    /**
     * 获取今日打卡状态
     *
     * @param employeeId 员工ID
     * @return 打卡状态
     */
    @GetMapping("/status")
    public Result<CheckinStatusVo> getTodayStatus(@RequestParam Long employeeId) {
        CheckinStatusVo status = checkinRecordService.getTodayStatus(employeeId);
        return Result.success(status);
    }

    /**
     * 查询打卡历史记录
     *
     * @param request 查询请求
     * @return 历史记录
     */
    @PostMapping("/history")
    public Result<PageResult<CheckinRecordVo>> queryHistory(@RequestBody CheckinHistoryQueryRequest request) {
        PageResult<CheckinRecordVo> result = checkinRecordService.queryHistory(request);
        return Result.success(result);
    }

    /**
     * 获取考勤统计数据
     *
     * @param employeeId 员工ID
     * @param yearMonth 年月（格式：yyyy-MM）
     * @return 统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam Long employeeId,
            @RequestParam(required = false) String yearMonth) {
        Map<String, Object> statistics = checkinRecordService.getStatistics(employeeId, yearMonth);
        return Result.success(statistics);
    }
}
