package com.attendance.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 打卡历史查询请求DTO
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
public class CheckinHistoryQueryRequest {

    /**
     * 员工ID
     */
    private Long employeeId;

    /**
     * 记录类型：all-全部、checkin-打卡记录、leave-请假记录
     */
    private String type;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
