package com.attendance.service.impl;

import com.attendance.common.Result;
import com.attendance.entity.Employee;
import com.attendance.repository.EmployeeRepository;
import com.attendance.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Employee> create(Employee employee) {
        if (employee.getEmployeeNo() == null || employee.getEmployeeNo().trim().isEmpty()) {
            return Result.error("Employee number cannot be empty");
        }
        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            return Result.error("Employee name cannot be empty");
        }

        Optional<Employee> existing = employeeRepository.findByEmployeeNo(employee.getEmployeeNo());
        if (existing.isPresent()) {
            return Result.error("Employee number already exists");
        }

        employee = employeeRepository.save(employee);
        return Result.success(employee);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Employee> update(Employee employee) {
        if (employee.getId() == null) {
            return Result.error("Employee ID cannot be empty");
        }

        Optional<Employee> existingOpt = employeeRepository.findById(employee.getId());
        if (!existingOpt.isPresent()) {
            return Result.error("Employee not found");
        }

        Employee existing = existingOpt.get();
        if (employee.getName() != null) {
            existing.setName(employee.getName());
        }
        if (employee.getDepartment() != null) {
            existing.setDepartment(employee.getDepartment());
        }
        if (employee.getPosition() != null) {
            existing.setPosition(employee.getPosition());
        }
        if (employee.getPhone() != null) {
            existing.setPhone(employee.getPhone());
        }
        if (employee.getEmail() != null) {
            existing.setEmail(employee.getEmail());
        }
        if (employee.getStatus() != null) {
            existing.setStatus(employee.getStatus());
        }

        return Result.success(employeeRepository.save(existing));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            return Result.error("Employee not found");
        }
        employeeRepository.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<Employee> getById(Long id) {
        Optional<Employee> employeeOpt = employeeRepository.findById(id);
        if (!employeeOpt.isPresent()) {
            return Result.error("Employee not found");
        }
        return Result.success(employeeOpt.get());
    }

    @Override
    public Result<List<Employee>> getAll() {
        List<Employee> employees = employeeRepository.findAll();
        return Result.success(employees);
    }

    @Override
    public Result<Employee> getByEmployeeNo(String employeeNo) {
        Optional<Employee> employeeOpt = employeeRepository.findByEmployeeNo(employeeNo);
        if (!employeeOpt.isPresent()) {
            return Result.error("Employee not found");
        }
        return Result.success(employeeOpt.get());
    }
}
