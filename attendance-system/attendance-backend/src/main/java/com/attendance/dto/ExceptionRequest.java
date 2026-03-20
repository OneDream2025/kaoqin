package com.attendance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExceptionRequest {

    @NotNull(message = "员工ID不能为空")
    private Long employeeId;

    private Long attendanceId;

    @NotNull(message = "异常类型不能为空")
    private String exceptionType;

    @NotNull(message = "异常日期不能为空")
    private String exceptionDate;

    private String reason;
}
