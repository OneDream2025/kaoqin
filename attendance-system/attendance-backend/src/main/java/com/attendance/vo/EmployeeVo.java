package com.attendance.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 员工信息VO
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
public class EmployeeVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
     */
    private Long id;

    /**
     * 员工编号
     */
    private String employeeNo;

    /**
     * 员工姓名
     */
    private String name;

    /**
     * 部门
     */
    private String department;

    /**
     * 职位
     */
    private String position;

    /**
     * 年假余额
     */
    private Integer annualLeaveBalance;

    /**
     * 病假余额
     */
    private Integer sickLeaveBalance;

    /**
     * 事假已用天数
     */
    private Integer personalLeaveUsed;
}
