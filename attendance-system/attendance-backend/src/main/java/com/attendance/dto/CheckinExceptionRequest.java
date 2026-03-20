package com.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 异常打卡处理请求DTO
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
public class CheckinExceptionRequest {

    /**
     * 员工ID
     */
    @NotNull(message = "员工ID不能为空")
    private Long employeeId;

    /**
     * 异常日期
     */
    @NotNull(message = "异常日期不能为空")
    private LocalDate exceptionDate;

    /**
     * 异常类型：late-迟到、early-早退、forget_checkin-忘记打卡、forget_checkout-忘记下班打卡
     */
    @NotBlank(message = "异常类型不能为空")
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
    @NotBlank(message = "异常原因不能为空")
    private String reason;

    /**
     * 证明材料（图片URL，多个用逗号分隔）
     */
    private String proofMaterial;
}
