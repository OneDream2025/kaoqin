package com.attendance.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 打卡记录VO
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
public class CheckinRecordVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 员工ID
     */
    private Long employeeId;

    /**
     * 员工姓名
     */
    private String employeeName;

    /**
     * 打卡日期
     */
    private LocalDate checkinDate;

    /**
     * 上班打卡时间
     */
    private LocalTime checkinTime;

    /**
     * 下班打卡时间
     */
    private LocalTime checkoutTime;

    /**
     * 上班打卡方式
     */
    private String checkinMethod;

    /**
     * 下班打卡方式
     */
    private String checkoutMethod;

    /**
     * 上班打卡状态
     */
    private String checkinStatus;

    /**
     * 下班打卡状态
     */
    private String checkoutStatus;

    /**
     * 工作时长（分钟）
     */
    private Integer workDuration;

    /**
     * 状态描述
     */
    private String statusDesc;
}
