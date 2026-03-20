package com.attendance.controller;

import com.attendance.common.Result;
import com.attendance.entity.Employee;
import com.attendance.service.EmployeeService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/employee")
@lombok.RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public Result<Employee> create(@Valid @RequestBody Employee employee) {
        return employeeService.create(employee);
    }

    @PutMapping
    public Result<Employee> update(@RequestBody Employee employee) {
        return employeeService.update(employee);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return employeeService.delete(id);
    }

    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        return employeeService.getById(id);
    }

    @GetMapping("/list")
    public Result<List<Employee>> getAll() {
        return employeeService.getAll();
    }

    @GetMapping("/no/{employeeNo}")
    public Result<Employee> getByEmployeeNo(@PathVariable String employeeNo) {
        return employeeService.getByEmployeeNo(employeeNo);
    }
}
