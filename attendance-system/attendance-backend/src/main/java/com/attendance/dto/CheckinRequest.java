package com.attendance.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 打卡请求DTO
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
public class CheckinRequest {

    /**
     * 员工ID
     */
    @NotNull(message = "员工ID不能为空")
    private Long employeeId;

    /**
     * 打卡方式：face-人脸识别、fingerprint-指纹识别、qrcode-二维码、gps-GPS定位
     */
    @NotBlank(message = "打卡方式不能为空")
    private String method;

    /**
     * 经度
     */
    @NotNull(message = "经度不能为空")
    @DecimalMin(value = "-180.0", message = "经度范围错误")
    @DecimalMax(value = "180.0", message = "经度范围错误")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @NotNull(message = "纬度不能为空")
    @DecimalMin(value = "-90.0", message = "纬度范围错误")
    @DecimalMax(value = "90.0", message = "纬度范围错误")
    private BigDecimal latitude;

    /**
     * 验证数据（人脸/指纹特征、二维码标识等）
     */
    private String verifyData;
}
