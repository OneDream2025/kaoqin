package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 异常打卡处理实体类
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
@TableName("checkin_exception")
public class CheckinException {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 员工ID
     */
    private Long employeeId;

    /**
     * 异常日期
     */
    private LocalDate exceptionDate;

    /**
     * 异常类型：late-迟到、early-早退、forget_checkin-忘记打卡、forget_checkout-忘记下班打卡
     */
    private String exceptionType;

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
     * 证明材料（图片URL，多个用逗号分隔）
     */
    private String proofMaterial;

    /**
     * 处理状态：pending-待处理、approved-已批准、rejected-已拒绝
     */
    private String status;

    /**
     * 审批人ID
     */
    private Long approverId;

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

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标志：0-未删除，1-已删除
     */
    private Integer deleted;
}
