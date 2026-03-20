package com.attendance.config;

import com.attendance.entity.Employee;
import com.attendance.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        try {
            if (!employeeRepository.findByEmployeeNo("admin").isPresent()) {
                Employee admin = new Employee();
                admin.setEmployeeNo("admin");
                admin.setName("System Admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setDepartment("Admin Department");
                admin.setPosition("System Admin");
                admin.setPhone("13800138000");
                admin.setEmail("admin@company.com");
                admin.setRole("admin");
                admin.setStatus("active");
                admin.setCreateTime(LocalDateTime.now());

                employeeRepository.save(admin);
                log.info("Admin user created successfully: admin / admin123");
            }

            if (!employeeRepository.findByEmployeeNo("user001").isPresent()) {
                Employee user = new Employee();
                user.setEmployeeNo("user001");
                user.setName("Zhang San");
                user.setPassword(passwordEncoder.encode("123456"));
                user.setDepartment("Technology Department");
                user.setPosition("Software Engineer");
                user.setPhone("13800138001");
                user.setEmail("zhangsan@company.com");
                user.setRole("employee");
                user.setStatus("active");
                user.setCreateTime(LocalDateTime.now());

                employeeRepository.save(user);
                log.info("Test user created successfully: user001 / 123456");
            }
        } catch (Exception e) {
            log.error("Data initialization failed: {}", e.getMessage());
        }
    }
}
