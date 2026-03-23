package com.attendance.config;

import cn.hutool.crypto.digest.DigestUtil;
import com.attendance.entity.Employee;
import com.attendance.entity.LeaveBalance;
import com.attendance.entity.User;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.LeaveBalanceRepository;
import com.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        initDefaultEmployee();
        initDefaultAdminUser();
    }

    private void initDefaultEmployee() {
        String defaultEmployeeNo = "EMP001";
        Optional<Employee> existingEmployee = employeeRepository.findByEmployeeNo(defaultEmployeeNo);

        if (!existingEmployee.isPresent()) {
            Employee employee = new Employee();
            employee.setEmployeeNo(defaultEmployeeNo);
            employee.setName("Default User");
            employee.setDepartment("IT Department");
            employee.setPosition("Software Engineer");
            employee.setPhone("13800138000");
            employee.setEmail("user@example.com");
            employee.setStatus("active");

            employee = employeeRepository.save(employee);
            log.info("Initialized default employee: {}", employee.getName());

            LeaveBalance balance = new LeaveBalance();
            balance.setEmployeeId(employee.getId());
            balance.setYear(LocalDate.now().getYear());
            balance.setAnnualLeave(10);
            balance.setAnnualUsed(0);
            balance.setSickLeave(5);
            balance.setSickUsed(0);
            balance.setPersonalUsed(0);

            leaveBalanceRepository.save(balance);
            log.info("Initialized employee leave balance");
        }
    }

    private void initDefaultAdminUser() {
        String adminUsername = "admin";
        Optional<User> existingUser = userRepository.findByUsername(adminUsername);

        if (!existingUser.isPresent()) {
            User user = new User();
            user.setUsername(adminUsername);
            user.setPassword(DigestUtil.md5Hex("admin123"));
            user.setName("系统管理员");
            user.setRole("ADMIN");
            user.setPhone("13800138000");
            user.setEmail("admin@example.com");
            user.setStatus("active");

            userRepository.save(user);
            log.info("Initialized default admin user: {}", user.getUsername());
        }
    }
}
