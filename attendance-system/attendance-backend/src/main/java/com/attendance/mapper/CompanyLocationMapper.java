package com.attendance.mapper;

import com.attendance.entity.CompanyLocation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 公司打卡位置配置Mapper接口
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Mapper
public interface CompanyLocationMapper extends BaseMapper<CompanyLocation> {

    /**
     * 查询所有有效的打卡位置
     *
     * @return 打卡位置列表
     */
    @Select("SELECT * FROM company_location WHERE status = 1 AND deleted = 0")
    List<CompanyLocation> selectAllActive();
}
