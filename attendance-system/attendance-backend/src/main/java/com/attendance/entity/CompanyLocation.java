package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
     * 公司打卡位置配置实体类
     *
     * @author attendance-system
     * @date 2026-03-20
     */
    @Data
    @TableName("company_location")
    public class CompanyLocation {

        /**
         * 主键ID
         */
        @TableId(type = IdType.AUTO)
        private Long id;

        /**
         * 位置名称
         */
        private String name;

        /**
         * 地址
         */
        private String address;

        /**
         * 经度
         */
        private BigDecimal longitude;

        /**
         * 纬度
         */
        private BigDecimal latitude;

        /**
         * 有效打卡半径（米）
         */
        private Integer radius;

        /**
         * 上班时间
         */
        private String workStartTime;

        /**
         * 下班时间
         */
        private String workEndTime;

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
