package com.example.attendance.config;

import com.example.attendance.entity.Employee;
import com.example.attendance.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private EmployeeService employeeService;
    
    @Override
    public void run(String... args) {
        // 检查是否已有员工数据
        if (employeeService.findAll().isEmpty()) {
            // 创建测试员工
            Employee employee = new Employee();
            employee.setEmployeeNo("E001");
            employee.setName("张三");
            employee.setPhone("13800138001");
            employee.setEmail("zhangsan@example.com");
            employee.setDepartment("技术部");
            employee.setPosition("高级工程师");
            employee.setHireDate(LocalDateTime.now());
            employee.setStatus(1);
            employeeService.save(employee);
            
            System.out.println("测试员工数据已初始化：张三 (E001)");
        }
    }
}
