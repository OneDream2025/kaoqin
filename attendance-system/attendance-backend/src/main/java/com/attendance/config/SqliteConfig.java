package com.attendance.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * SQLite数据库配置
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Slf4j
@Configuration
public class SqliteConfig {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 初始化数据库表
     */
    @PostConstruct
    public void initDatabase() {
        try {
            log.info("开始初始化SQLite数据库...");

            // 创建员工表
            createEmployeeTable();

            // 创建打卡记录表
            createCheckinRecordTable();

            // 创建异常打卡处理表
            createCheckinExceptionTable();

            // 创建公司位置配置表
            createCompanyLocationTable();

            // 初始化测试数据
            initTestData();

            log.info("SQLite数据库初始化完成");
        } catch (Exception e) {
            log.error("初始化SQLite数据库失败", e);
        }
    }

    private void createEmployeeTable() {
        String sql = "CREATE TABLE IF NOT EXISTS employee (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "employee_no VARCHAR(50) NOT NULL UNIQUE," +
                "name VARCHAR(100) NOT NULL," +
                "department VARCHAR(100)," +
                "position VARCHAR(100)," +
                "phone VARCHAR(20)," +
                "email VARCHAR(100)," +
                "face_data TEXT," +
                "fingerprint_data TEXT," +
                "qr_code VARCHAR(100)," +
                "annual_leave_balance INTEGER DEFAULT 5," +
                "sick_leave_balance INTEGER DEFAULT 3," +
                "personal_leave_used INTEGER DEFAULT 0," +
                "status INTEGER DEFAULT 1," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "deleted INTEGER DEFAULT 0" +
                ")";
        jdbcTemplate.execute(sql);
        log.info("员工表创建成功或已存在");
    }

    private void createCheckinRecordTable() {
        String sql = "CREATE TABLE IF NOT EXISTS checkin_record (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "employee_id INTEGER NOT NULL," +
                "checkin_date DATE NOT NULL," +
                "checkin_time TIME," +
                "checkout_time TIME," +
                "checkin_method VARCHAR(50)," +
                "checkout_method VARCHAR(50)," +
                "checkin_status VARCHAR(50)," +
                "checkout_status VARCHAR(50)," +
                "checkin_longitude DECIMAL(10, 7)," +
                "checkin_latitude DECIMAL(10, 7)," +
                "checkout_longitude DECIMAL(10, 7)," +
                "checkout_latitude DECIMAL(10, 7)," +
                "work_duration INTEGER," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "deleted INTEGER DEFAULT 0," +
                "UNIQUE(employee_id, checkin_date)" +
                ")";
        jdbcTemplate.execute(sql);
        log.info("打卡记录表创建成功或已存在");
    }

    private void createCheckinExceptionTable() {
        String sql = "CREATE TABLE IF NOT EXISTS checkin_exception (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "employee_id INTEGER NOT NULL," +
                "exception_date DATE NOT NULL," +
                "exception_type VARCHAR(50) NOT NULL," +
                "should_check_time TIME," +
                "actual_check_time TIME," +
                "reason TEXT NOT NULL," +
                "proof_material TEXT," +
                "status VARCHAR(50) DEFAULT 'pending'," +
                "approver_id INTEGER," +
                "approval_comment TEXT," +
                "approval_time TIMESTAMP," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "deleted INTEGER DEFAULT 0" +
                ")";
        jdbcTemplate.execute(sql);
        log.info("异常打卡处理表创建成功或已存在");
    }

    private void createCompanyLocationTable() {
        String sql = "CREATE TABLE IF NOT EXISTS company_location (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name VARCHAR(100) NOT NULL," +
                "address VARCHAR(200)," +
                "longitude DECIMAL(10, 7) NOT NULL," +
                "latitude DECIMAL(10, 7) NOT NULL," +
                "radius INTEGER DEFAULT 500," +
                "work_start_time VARCHAR(10) DEFAULT '09:00'," +
                "work_end_time VARCHAR(10) DEFAULT '18:00'," +
                "status INTEGER DEFAULT 1," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "deleted INTEGER DEFAULT 0" +
                ")";
        jdbcTemplate.execute(sql);
        log.info("公司位置配置表创建成功或已存在");
    }

    private void initTestData() {
        // 检查是否已有数据
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employee WHERE deleted = 0", Integer.class);
        if (count != null && count > 0) {
            log.info("测试数据已存在，跳过初始化");
            return;
        }

        // 插入测试员工数据
        jdbcTemplate.update(
                "INSERT INTO employee (employee_no, name, department, position, phone, email, qr_code, annual_leave_balance, sick_leave_balance) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                "EMP001", "张三", "技术部", "高级工程师", "13800138001", "zhangsan@company.com", "QR001", 5, 3);

        jdbcTemplate.update(
                "INSERT INTO employee (employee_no, name, department, position, phone, email, qr_code, annual_leave_balance, sick_leave_balance) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                "EMP002", "李四", "产品部", "产品经理", "13800138002", "lisi@company.com", "QR002", 5, 3);

        // 插入公司位置数据（北京市朝阳区科技园区A座附近）
        jdbcTemplate.update(
                "INSERT INTO company_location (name, address, longitude, latitude, radius, work_start_time, work_end_time) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                "总部大楼", "北京市朝阳区科技园区A座", 116.397428, 39.90923, 500, "09:00", "18:00");

        log.info("测试数据初始化完成");
    }
}
