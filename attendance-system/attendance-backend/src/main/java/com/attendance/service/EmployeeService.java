package com.attendance.service;

import com.attendance.common.Result;
import com.attendance.entity.Employee;
import java.util.List;

public interface EmployeeService {

    Result<Employee> create(Employee employee);

    Result<Employee> update(Employee employee);

    Result<Void> delete(Long id);

    Result<Employee> getById(Long id);

    Result<List<Employee>> getAll();

    Result<Employee> getByEmployeeNo(String employeeNo);
}
