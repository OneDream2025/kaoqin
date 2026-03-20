package com.attendance.service.impl;

import com.attendance.entity.Employee;
import com.attendance.exception.BusinessException;
import com.attendance.mapper.EmployeeMapper;
import com.attendance.service.EmployeeService;
import com.attendance.vo.EmployeeVo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 员工Service实现类
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    @Override
    public EmployeeVo getEmployeeVoById(Long id) {
        Employee employee = getById(id);
        if (employee == null) {
            return null;
        }
        EmployeeVo vo = new EmployeeVo();
        BeanUtils.copyProperties(employee, vo);
        return vo;
    }

    @Override
    public Employee validateEmployee(Long employeeId) {
        if (employeeId == null) {
            throw new BusinessException("员工ID不能为空");
        }
        Employee employee = getById(employeeId);
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }
        if (employee.getStatus() != null && employee.getStatus() == 0) {
            throw new BusinessException("员工账号已被禁用");
        }
        if (employee.getDeleted() != null && employee.getDeleted() == 1) {
            throw new BusinessException("员工账号已被删除");
        }
        return employee;
    }
}
