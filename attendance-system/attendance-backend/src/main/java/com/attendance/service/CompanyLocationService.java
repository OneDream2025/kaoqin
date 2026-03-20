package com.attendance.service;

import com.attendance.entity.CompanyLocation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

/**
 * 公司打卡位置配置Service接口
 *
 * @author attendance-system
 * @date 2026-03-20
 */
public interface CompanyLocationService extends IService<CompanyLocation> {

    /**
     * 验证打卡位置是否在有效范围内
     *
     * @param longitude 经度
     * @param latitude 纬度
     * @return 是否在有效范围内
     */
    boolean validateLocation(BigDecimal longitude, BigDecimal latitude);

    /**
     * 获取默认的公司位置
     *
     * @return 公司位置
     */
    CompanyLocation getDefaultLocation();
}
