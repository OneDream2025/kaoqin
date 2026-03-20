package com.attendance.controller;

import com.attendance.entity.Employee;
import com.attendance.service.EmployeeService;
import com.attendance.vo.EmployeeVo;
import com.attendance.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工Controller
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Slf4j
@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /**
     * 获取员工信息
     *
     * @param id 员工ID
     * @return 员工信息
     */
    @GetMapping("/{id}")
    public Result<EmployeeVo> getEmployee(@PathVariable Long id) {
        EmployeeVo vo = employeeService.getEmployeeVoById(id);
        return Result.success(vo);
    }

    /**
     * 获取所有员工列表
     *
     * @return 员工列表
     */
    @GetMapping("/list")
    public Result<List<Employee>> listEmployees() {
        List<Employee> list = employeeService.list();
        return Result.success(list);
    }
}
