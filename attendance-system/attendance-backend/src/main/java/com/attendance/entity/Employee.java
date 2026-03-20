package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 员工实体类
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
@TableName("employee")
public class Employee {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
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
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 人脸特征数据（Base64编码）
     */
    private String faceData;

    /**
     * 指纹特征数据（Base64编码）
     */
    private String fingerprintData;

    /**
     * 二维码唯一标识
     */
    private String qrCode;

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

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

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
