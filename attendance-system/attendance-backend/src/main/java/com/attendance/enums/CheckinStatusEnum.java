package com.attendance.enums;

import lombok.Getter;

/**
 * 打卡状态枚举
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Getter
public enum CheckinStatusEnum {

    /**
     * 正常
     */
    NORMAL("normal", "正常"),

    /**
     * 迟到
     */
    LATE("late", "迟到"),

    /**
     * 早退
     */
    EARLY("early", "早退"),

    /**
     * 缺卡
     */
    ABSENT("absent", "缺卡"),

    /**
     * 请假
     */
    LEAVE("leave", "请假");

    private final String code;
    private final String desc;

    CheckinStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static CheckinStatusEnum getByCode(String code) {
        for (CheckinStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
