package com.attendance.config;

import com.attendance.entity.Employee;
import com.attendance.entity.LeaveBalance;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.LeaveBalanceRepository;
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

    @Override
    public void run(String... args) {
        initDefaultEmployee();
    }

    private void initDefaultEmployee() {
        String defaultEmployeeNo = "EMP001";
        Optional<Employee> existingEmployee = employeeRepository.findByEmployeeNo(defaultEmployeeNo);

        if (!existingEmployee.isPresent()) {
            Employee employee = new Employee();
            employee.setEmployeeNo(defaultEmployeeNo);
            employee.setName("张三");
            employee.setDepartment("技术部");
            employee.setPosition("软件工程师");
            employee.setPhone("13800138000");
            employee.setEmail("zhangsan@example.com");
            employee.setStatus("active");

            employee = employeeRepository.save(employee);
            log.info("初始化默认员工: {}", employee.getName());

            LeaveBalance balance = new LeaveBalance();
            balance.setEmployeeId(employee.getId());
            balance.setYear(LocalDate.now().getYear());
            balance.setAnnualLeave(10);
            balance.setAnnualUsed(0);
            balance.setSickLeave(5);
            balance.setSickUsed(0);
            balance.setPersonalUsed(0);

            leaveBalanceRepository.save(balance);
            log.info("初始化员工假期余额");
        }
    }
}
