package com.attendance.enums;

import lombok.Getter;

/**
 * 打卡方式枚举
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Getter
public enum CheckinMethodEnum {

    /**
     * 人脸识别
     */
    FACE("face", "人脸识别"),

    /**
     * 指纹识别
     */
    FINGERPRINT("fingerprint", "指纹识别"),

    /**
     * 二维码
     */
    QRCODE("qrcode", "二维码"),

    /**
     * GPS定位
     */
    GPS("gps", "GPS定位");

    private final String code;
    private final String desc;

    CheckinMethodEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static CheckinMethodEnum getByCode(String code) {
        for (CheckinMethodEnum method : values()) {
            if (method.getCode().equals(code)) {
                return method;
            }
        }
        return null;
    }
}
