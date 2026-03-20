package com.attendance.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalTime;

/**
 * 打卡状态VO
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Data
public class CheckinStatusVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否已上班打卡
     */
    private Boolean checkedIn;

    /**
     * 是否已下班打卡
     */
    private Boolean checkedOut;

    /**
     * 上班打卡时间
     */
    private LocalTime checkinTime;

    /**
     * 下班打卡时间
     */
    private LocalTime checkoutTime;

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
}
