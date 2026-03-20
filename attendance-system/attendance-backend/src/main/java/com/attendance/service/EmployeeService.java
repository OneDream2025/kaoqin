package com.attendance.service;

import com.attendance.entity.Employee;
import com.attendance.vo.EmployeeVo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 员工Service接口
 *
 * @author attendance-system
 * @date 2026-03-20
 */
public interface EmployeeService extends IService<Employee> {

    /**
     * 根据ID获取员工信息
     *
     * @param id 员工ID
     * @return 员工信息VO
     */
    EmployeeVo getEmployeeVoById(Long id);

    /**
     * 验证员工是否存在且有效
     *
     * @param employeeId 员工ID
     * @return 员工实体
     */
    Employee validateEmployee(Long employeeId);
}
