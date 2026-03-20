package com.attendance.enums;

import lombok.Getter;

/**
 * 异常打卡处理状态枚举
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Getter
public enum ExceptionStatusEnum {

    /**
     * 待处理
     */
    PENDING("pending", "待处理"),

    /**
     * 已批准
     */
    APPROVED("approved", "已批准"),

    /**
     * 已拒绝
     */
    REJECTED("rejected", "已拒绝");

    private final String code;
    private final String desc;

    ExceptionStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static ExceptionStatusEnum getByCode(String code) {
        for (ExceptionStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
