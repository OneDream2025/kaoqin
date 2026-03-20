package com.example.attendance.service;

import com.example.attendance.entity.Employee;
import com.example.attendance.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }
    
    public Employee findById(Long id) {
        return employeeRepository.findById(id).orElse(null);
    }
    
    public Employee findByEmployeeNo(String employeeNo) {
        return employeeRepository.findByEmployeeNo(employeeNo).orElse(null);
    }
    
    public Employee save(Employee employee) {
        return employeeRepository.save(employee);
    }
    
    public void delete(Long id) {
        employeeRepository.deleteById(id);
    }
}
