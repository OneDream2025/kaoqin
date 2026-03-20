package com.attendance.mapper;

import com.attendance.entity.Employee;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 员工Mapper接口
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
}
