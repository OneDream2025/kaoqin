package com.attendance.service;

import com.attendance.dto.CheckinRequest;
import com.attendance.dto.CheckinHistoryQueryRequest;
import com.attendance.entity.CheckinRecord;
import com.attendance.vo.CheckinRecordVo;
import com.attendance.vo.CheckinStatusVo;
import com.attendance.vo.PageResult;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDate;

/**
 * 打卡记录Service接口
 *
 * @author attendance-system
 * @date 2026-03-20
 */
public interface CheckinRecordService extends IService<CheckinRecord> {

    /**
     * 上班打卡
     *
     * @param request 打卡请求
     * @return 打卡记录
     */
    CheckinRecord checkin(CheckinRequest request);

    /**
     * 下班打卡
     *
     * @param request 打卡请求
     * @return 打卡记录
     */
    CheckinRecord checkout(CheckinRequest request);

    /**
     * 获取今日打卡状态
     *
     * @param employeeId 员工ID
     * @return 打卡状态
     */
    CheckinStatusVo getTodayStatus(Long employeeId);

    /**
     * 查询打卡历史记录
     *
     * @param request 查询请求
     * @return 分页结果
     */
    PageResult<CheckinRecordVo> queryHistory(CheckinHistoryQueryRequest request);

    /**
     * 根据员工ID和日期查询打卡记录
     *
     * @param employeeId 员工ID
     * @param date 日期
     * @return 打卡记录
     */
    CheckinRecord getByEmployeeAndDate(Long employeeId, LocalDate date);

    /**
     * 统计考勤数据
     *
     * @param employeeId 员工ID
     * @param yearMonth 年月（格式：yyyy-MM）
     * @return 统计数据
     */
    java.util.Map<String, Object> getStatistics(Long employeeId, String yearMonth);
}
