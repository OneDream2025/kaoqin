package com.attendance.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 异常打卡处理VO
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
public class CheckinExceptionVo implements Serializable {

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
     * 异常日期
     */
    private LocalDate exceptionDate;

    /**
     * 异常类型
     */
    private String exceptionType;

    /**
     * 异常类型描述
     */
    private String exceptionTypeDesc;

    /**
     * 应打卡时间
     */
    private LocalTime shouldCheckTime;

    /**
     * 实际打卡时间
     */
    private LocalTime actualCheckTime;

    /**
     * 异常原因
     */
    private String reason;

    /**
     * 证明材料
     */
    private String proofMaterial;

    /**
     * 处理状态
     */
    private String status;

    /**
     * 处理状态描述
     */
    private String statusDesc;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批意见
     */
    private String approvalComment;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
