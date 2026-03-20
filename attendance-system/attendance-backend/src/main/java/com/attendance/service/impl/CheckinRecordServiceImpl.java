package com.attendance.service.impl;

import com.attendance.dto.CheckinHistoryQueryRequest;
import com.attendance.dto.CheckinRequest;
import com.attendance.entity.CheckinRecord;
import com.attendance.entity.CompanyLocation;
import com.attendance.entity.Employee;
import com.attendance.enums.CheckinMethodEnum;
import com.attendance.enums.CheckinStatusEnum;
import com.attendance.enums.CheckinTypeEnum;
import com.attendance.exception.BusinessException;
import com.attendance.mapper.CheckinRecordMapper;
import com.attendance.service.CheckinRecordService;
import com.attendance.service.CompanyLocationService;
import com.attendance.service.EmployeeService;
import com.attendance.utils.DateUtil;
import com.attendance.vo.CheckinRecordVo;
import com.attendance.vo.CheckinStatusVo;
import com.attendance.vo.PageResult;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 打卡记录Service实现类
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Slf4j
@Service
public class CheckinRecordServiceImpl extends ServiceImpl<CheckinRecordMapper, CheckinRecord>
        implements CheckinRecordService {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private CompanyLocationService companyLocationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinRecord checkin(CheckinRequest request) {
        // 验证员工
        Employee employee = employeeService.validateEmployee(request.getEmployeeId());

        // 验证打卡位置
        boolean isValidLocation = companyLocationService.validateLocation(request.getLongitude(), request.getLatitude());
        if (!isValidLocation) {
            throw new BusinessException("当前位置不在有效打卡范围内");
        }

        // 验证打卡方式
        CheckinMethodEnum method = CheckinMethodEnum.getByCode(request.getMethod());
        if (method == null) {
            throw new BusinessException("无效的打卡方式");
        }

        // 验证打卡方式对应的数据
        validateCheckinMethod(method, request.getVerifyData(), employee);

        // 查询今日是否已打卡
        LocalDate today = LocalDate.now();
        CheckinRecord record = baseMapper.selectByEmployeeAndDate(request.getEmployeeId(), today);
        if (record != null && record.getCheckinTime() != null) {
            throw new BusinessException("今日已完成上班打卡，请勿重复打卡");
        }

        // 判断打卡状态（是否迟到）
        LocalTime now = LocalTime.now();
        String status = DateUtil.isLate(now) ? CheckinStatusEnum.LATE.getCode() : CheckinStatusEnum.NORMAL.getCode();

        // 创建或更新打卡记录
        if (record == null) {
            record = new CheckinRecord();
            record.setEmployeeId(request.getEmployeeId());
            record.setCheckinDate(today);
            record.setCreateTime(LocalDateTime.now());
        }

        record.setCheckinTime(now);
        record.setCheckinMethod(method.getCode());
        record.setCheckinStatus(status);
        record.setCheckinLongitude(request.getLongitude());
        record.setCheckinLatitude(request.getLatitude());
        record.setUpdateTime(LocalDateTime.now());
        record.setDeleted(0);

        saveOrUpdate(record);

        log.info("员工[{}]上班打卡成功，时间：{}，状态：{}，方式：{}",
                employee.getName(), now, status, method.getDesc());

        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinRecord checkout(CheckinRequest request) {
        // 验证员工
        Employee employee = employeeService.validateEmployee(request.getEmployeeId());

        // 验证打卡位置
        boolean isValidLocation = companyLocationService.validateLocation(request.getLongitude(), request.getLatitude());
        if (!isValidLocation) {
            throw new BusinessException("当前位置不在有效打卡范围内");
        }

        // 验证打卡方式
        CheckinMethodEnum method = CheckinMethodEnum.getByCode(request.getMethod());
        if (method == null) {
            throw new BusinessException("无效的打卡方式");
        }

        // 验证打卡方式对应的数据
        validateCheckinMethod(method, request.getVerifyData(), employee);

        // 查询今日打卡记录
        LocalDate today = LocalDate.now();
        CheckinRecord record = baseMapper.selectByEmployeeAndDate(request.getEmployeeId(), today);
        if (record == null || record.getCheckinTime() == null) {
            throw new BusinessException("您尚未进行上班打卡，无法下班打卡");
        }

        if (record.getCheckoutTime() != null) {
            throw new BusinessException("今日已完成下班打卡，请勿重复打卡");
        }

        // 判断打卡状态（是否早退）
        LocalTime now = LocalTime.now();
        String status = DateUtil.isEarlyLeave(now) ? CheckinStatusEnum.EARLY.getCode() : CheckinStatusEnum.NORMAL.getCode();

        // 计算工作时长
        int workDuration = DateUtil.calculateDurationMinutes(record.getCheckinTime(), now);

        // 更新打卡记录
        record.setCheckoutTime(now);
        record.setCheckoutMethod(method.getCode());
        record.setCheckoutStatus(status);
        record.setCheckoutLongitude(request.getLongitude());
        record.setCheckoutLatitude(request.getLatitude());
        record.setWorkDuration(workDuration);
        record.setUpdateTime(LocalDateTime.now());

        updateById(record);

        log.info("员工[{}]下班打卡成功，时间：{}，状态：{}，工作时长：{}分钟",
                employee.getName(), now, status, workDuration);

        return record;
    }

    @Override
    public CheckinStatusVo getTodayStatus(Long employeeId) {
        employeeService.validateEmployee(employeeId);

        LocalDate today = LocalDate.now();
        CheckinRecord record = baseMapper.selectByEmployeeAndDate(employeeId, today);

        CheckinStatusVo vo = new CheckinStatusVo();
        vo.setCheckedIn(record != null && record.getCheckinTime() != null);
        vo.setCheckedOut(record != null && record.getCheckoutTime() != null);
        vo.setCheckinTime(record != null ? record.getCheckinTime() : null);
        vo.setCheckoutTime(record != null ? record.getCheckoutTime() : null);
        vo.setCheckinStatus(record != null ? record.getCheckinStatus() : null);
        vo.setCheckoutStatus(record != null ? record.getCheckoutStatus() : null);
        vo.setWorkDuration(record != null ? record.getWorkDuration() : null);

        return vo;
    }

    @Override
    public PageResult<CheckinRecordVo> queryHistory(CheckinHistoryQueryRequest request) {
        if (request.getEmployeeId() == null) {
            throw new BusinessException("员工ID不能为空");
        }

        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();

        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        List<CheckinRecordVo> list = baseMapper.selectHistoryList(request.getEmployeeId(), startDate, endDate);

        // 计算总记录数
        long total = list.size();

        // 分页处理
        int pageNum = request.getPageNum();
        int pageSize = request.getPageSize();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, list.size());

        List<CheckinRecordVo> pageList = fromIndex < list.size() ? list.subList(fromIndex, toIndex) : java.util.Collections.emptyList();

        return new PageResult<>(total, pageList, pageNum, pageSize);
    }

    @Override
    public CheckinRecord getByEmployeeAndDate(Long employeeId, LocalDate date) {
        return baseMapper.selectByEmployeeAndDate(employeeId, date);
    }

    @Override
    public Map<String, Object> getStatistics(Long employeeId, String yearMonth) {
        if (employeeId == null) {
            throw new BusinessException("员工ID不能为空");
        }

        if (yearMonth == null || yearMonth.isEmpty()) {
            yearMonth = YearMonth.now().toString();
        }

        YearMonth ym = YearMonth.parse(yearMonth);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();

        Map<String, Object> statistics = baseMapper.selectStatistics(employeeId, startDate, endDate);
        if (statistics == null) {
            statistics = new HashMap<>();
            statistics.put("normal_count", 0);
            statistics.put("late_count", 0);
            statistics.put("early_count", 0);
        }

        // 计算应出勤天数（工作日）
        int workDays = calculateWorkDays(startDate, endDate);
        statistics.put("work_days", workDays);

        return statistics;
    }

    /**
     * 验证打卡方式
     *
     * @param method 打卡方式
     * @param verifyData 验证数据
     * @param employee 员工
     */
    private void validateCheckinMethod(CheckinMethodEnum method, String verifyData, Employee employee) {
        switch (method) {
            case FACE:
                // 人脸识别验证（简化处理，实际应调用人脸识别服务）
                if (employee.getFaceData() == null || employee.getFaceData().isEmpty()) {
                    throw new BusinessException("您尚未录入人脸信息");
                }
                // TODO: 调用人脸识别服务进行比对
                break;
            case FINGERPRINT:
                // 指纹识别验证（简化处理，实际应调用指纹识别服务）
                if (employee.getFingerprintData() == null || employee.getFingerprintData().isEmpty()) {
                    throw new BusinessException("您尚未录入指纹信息");
                }
                // TODO: 调用指纹识别服务进行比对
                break;
            case QRCODE:
                // 二维码验证
                if (verifyData == null || verifyData.isEmpty()) {
                    throw new BusinessException("二维码数据不能为空");
                }
                if (!verifyData.equals(employee.getQrCode())) {
                    throw new BusinessException("二维码验证失败");
                }
                break;
            case GPS:
                // GPS定位已在位置验证中处理
                break;
            default:
                throw new BusinessException("不支持的打卡方式");
        }
    }

    /**
     * 计算工作日天数
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 工作日天数
     */
    private int calculateWorkDays(LocalDate startDate, LocalDate endDate) {
        int workDays = 0;
        LocalDate date = startDate;
        while (!date.isAfter(endDate)) {
            // 简单处理：周一到周五为工作日
            int dayOfWeek = date.getDayOfWeek().getValue();
            if (dayOfWeek >= 1 && dayOfWeek <= 5) {
                workDays++;
            }
            date = date.plusDays(1);
        }
        return workDays;
    }
}
