package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 打卡记录实体类
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
@TableName("checkin_record")
public class CheckinRecord {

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
     * 上班打卡方式：face-人脸识别、fingerprint-指纹识别、qrcode-二维码、gps-GPS定位
     */
    private String checkinMethod;

    /**
     * 下班打卡方式
     */
    private String checkoutMethod;

    /**
     * 上班打卡状态：normal-正常、late-迟到
     */
    private String checkinStatus;

    /**
     * 下班打卡状态：normal-正常、early-早退
     */
    private String checkoutStatus;

    /**
     * 上班打卡经度
     */
    private BigDecimal checkinLongitude;

    /**
     * 上班打卡纬度
     */
    private BigDecimal checkinLatitude;

    /**
     * 下班打卡经度
     */
    private BigDecimal checkoutLongitude;

    /**
     * 下班打卡纬度
     */
    private BigDecimal checkoutLatitude;

    /**
     * 工作时长（分钟）
     */
    private Integer workDuration;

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
