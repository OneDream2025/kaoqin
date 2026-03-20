package com.attendance.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 距离计算工具类
 *
 * @author attendance-system
 * @date 2026-03-20
 */
public class DistanceUtil {

    /**
     * 地球半径（米）
     */
    private static final double EARTH_RADIUS = 6371000;

    /**
     * 将角度转换为弧度
     *
     * @param degree 角度
     * @return 弧度
     */
    private static double toRadians(double degree) {
        return degree * Math.PI / 180;
    }

    /**
     * 计算两点之间的距离（使用Haversine公式）
     *
     * @param lat1 点1纬度
     * @param lon1 点1经度
     * @param lat2 点2纬度
     * @param lon2 点2经度
     * @return 距离（米）
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = toRadians(lat2 - lat1);
        double dLon = toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(toRadians(lat1)) * Math.cos(toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    /**
     * 计算两点之间的距离
     *
     * @param lat1 点1纬度
     * @param lon1 点1经度
     * @param lat2 点2纬度
     * @param lon2 点2经度
     * @return 距离（米）
     */
    public static double calculateDistance(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        return calculateDistance(
                lat1.doubleValue(),
                lon1.doubleValue(),
                lat2.doubleValue(),
                lon2.doubleValue()
        );
    }

    /**
     * 判断是否在有效范围内
     *
     * @param lat1 点1纬度
     * @param lon1 点1经度
     * @param lat2 点2纬度
     * @param lon2 点2经度
     * @param radius 有效半径（米）
     * @return 是否在有效范围内
     */
    public static boolean isWithinRange(double lat1, double lon1, double lat2, double lon2, double radius) {
        double distance = calculateDistance(lat1, lon1, lat2, lon2);
        return distance <= radius;
    }

    /**
     * 判断是否在有效范围内
     *
     * @param lat1 点1纬度
     * @param lon1 点1经度
     * @param lat2 点2纬度
     * @param lon2 点2经度
     * @param radius 有效半径（米）
     * @return 是否在有效范围内
     */
    public static boolean isWithinRange(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2, Integer radius) {
        double distance = calculateDistance(lat1, lon1, lat2, lon2);
        return distance <= radius;
    }
}
