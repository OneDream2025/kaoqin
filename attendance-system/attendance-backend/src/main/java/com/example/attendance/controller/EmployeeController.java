package com.example.attendance.controller;

import com.example.attendance.common.Result;
import com.example.attendance.entity.Employee;
import com.example.attendance.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;
    
    @GetMapping
    public Result<List<Employee>> findAll() {
        List<Employee> employees = employeeService.findAll();
        return Result.success(employees);
    }
    
    @GetMapping("/{id}")
    public Result<Employee> findById(@PathVariable Long id) {
        Employee employee = employeeService.findById(id);
        if (employee == null) {
            return Result.error("Employee not found");
        }
        return Result.success(employee);
    }
    
    @GetMapping("/no/{employeeNo}")
    public Result<Employee> findByEmployeeNo(@PathVariable String employeeNo) {
        Employee employee = employeeService.findByEmployeeNo(employeeNo);
        if (employee == null) {
            return Result.error("Employee not found");
        }
        return Result.success(employee);
    }
    
    @PostMapping
    public Result<Employee> save(@RequestBody Employee employee) {
        Employee saved = employeeService.save(employee);
        return Result.success(saved);
    }
    
    @PutMapping("/{id}")
    public Result<Employee> update(@PathVariable Long id, @RequestBody Employee employee) {
        Employee existing = employeeService.findById(id);
        if (existing == null) {
            return Result.error("Employee not found");
        }
        employee.setId(id);
        Employee updated = employeeService.save(employee);
        return Result.success(updated);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Employee existing = employeeService.findById(id);
        if (existing == null) {
            return Result.error("Employee not found");
        }
        employeeService.delete(id);
        return Result.success();
    }
}
