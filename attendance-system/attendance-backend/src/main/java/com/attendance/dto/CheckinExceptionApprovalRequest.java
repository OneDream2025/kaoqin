package com.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 异常打卡审批请求DTO
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
public class CheckinExceptionApprovalRequest {

    /**
     * 异常记录ID
     */
    @NotNull(message = "异常记录ID不能为空")
    private Long id;

    /**
     * 审批状态：approved-已批准、rejected-已拒绝
     */
    @NotBlank(message = "审批状态不能为空")
    private String status;

    /**
     * 审批人ID
     */
    @NotNull(message = "审批人ID不能为空")
    private Long approverId;

    /**
     * 审批意见
     */
    private String approvalComment;
}
