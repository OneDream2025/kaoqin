package com.attendance.enums;

import lombok.Getter;

/**
 * 打卡类型枚举
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Getter
public enum CheckinTypeEnum {

    /**
     * 上班打卡
     */
    CHECK_IN("check_in", "上班打卡"),

    /**
     * 下班打卡
     */
    CHECK_OUT("check_out", "下班打卡");

    private final String code;
    private final String desc;

    CheckinTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static CheckinTypeEnum getByCode(String code) {
        for (CheckinTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
