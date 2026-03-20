package com.attendance.service.impl;

import com.attendance.entity.CompanyLocation;
import com.attendance.exception.BusinessException;
import com.attendance.mapper.CompanyLocationMapper;
import com.attendance.service.CompanyLocationService;
import com.attendance.utils.DistanceUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 公司打卡位置配置Service实现类
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Slf4j
@Service
public class CompanyLocationServiceImpl extends ServiceImpl<CompanyLocationMapper, CompanyLocation>
        implements CompanyLocationService {

    @Override
    public boolean validateLocation(BigDecimal longitude, BigDecimal latitude) {
        List<CompanyLocation> locations = baseMapper.selectAllActive();
        if (locations.isEmpty()) {
            log.warn("未配置公司打卡位置");
            return false;
        }

        for (CompanyLocation location : locations) {
            boolean isInRange = DistanceUtil.isWithinRange(
                    latitude, longitude,
                    location.getLatitude(), location.getLongitude(),
                    location.getRadius()
            );
            if (isInRange) {
                log.info("打卡位置验证通过，位置：{}，地址：{}", location.getName(), location.getAddress());
                return true;
            }
        }

        log.warn("打卡位置不在有效范围内，经度：{}，纬度：{}", longitude, latitude);
        return false;
    }

    @Override
    public CompanyLocation getDefaultLocation() {
        List<CompanyLocation> locations = baseMapper.selectAllActive();
        if (locations.isEmpty()) {
            throw new BusinessException("未配置公司打卡位置");
        }
        return locations.get(0);
    }
}
