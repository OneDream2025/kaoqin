package com.attendance.service.impl;

import cn.hutool.core.util.StrUtil;
import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.dto.*;
import com.attendance.entity.Employee;
import com.attendance.entity.LeaveApplication;
import com.attendance.entity.LeaveBalance;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.LeaveApplicationRepository;
import com.attendance.repository.LeaveBalanceRepository;
import com.attendance.service.LeaveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveServiceImpl implements LeaveService {

    private final LeaveApplicationRepository leaveApplicationRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;

    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_APPROVED = "approved";
    private static final String STATUS_REJECTED = "rejected";
    private static final String STATUS_CANCELLED = "cancelled";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<LeaveApplicationDTO> apply(LeaveRequest request) {
        Long employeeId = request.getEmployeeId();

        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (!employeeOpt.isPresent()) {
            return Result.error("Employee not found");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            return Result.error("End date cannot be earlier than start date");
        }

        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        int daysInt = (int) days;

        String leaveType = request.getLeaveType();
        if ("annual".equals(leaveType) || "sick".equals(leaveType)) {
            Result<Void> balanceCheck = checkBalance(employeeId, leaveType, daysInt);
            if (balanceCheck.getCode() != 200) {
                return Result.error(balanceCheck.getMessage());
            }
        }

        LeaveApplication application = new LeaveApplication();
        application.setEmployeeId(employeeId);
        application.setLeaveType(leaveType);
        application.setStartDate(request.getStartDate());
        application.setEndDate(request.getEndDate());
        application.setDays(daysInt);
        application.setReason(request.getReason());
        application.setEmergencyContact(request.getEmergencyContact());
        application.setIsEmergency(request.getIsEmergency() != null && request.getIsEmergency());
        application.setStatus(STATUS_PENDING);

        application = leaveApplicationRepository.save(application);

        return Result.success(convertToDTO(application));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> cancel(Long id, Long employeeId) {
        Optional<LeaveApplication> appOpt = leaveApplicationRepository.findById(id);
        if (!appOpt.isPresent()) {
            return Result.error("Application not found");
        }

        LeaveApplication app = appOpt.get();
        if (!app.getEmployeeId().equals(employeeId)) {
            return Result.error("No permission to operate this application");
        }

        if (!STATUS_PENDING.equals(app.getStatus())) {
            return Result.error("Only pending applications can be cancelled");
        }

        app.setStatus(STATUS_CANCELLED);
        leaveApplicationRepository.save(app);

        return Result.success();
    }

    @Override
    public Result<LeaveApplicationDTO> getById(Long id) {
        Optional<LeaveApplication> appOpt = leaveApplicationRepository.findById(id);
        if (!appOpt.isPresent()) {
            return Result.error("Application not found");
        }
        return Result.success(convertToDTO(appOpt.get()));
    }

    @Override
    public Result<List<LeaveApplicationDTO>> getByEmployeeId(Long employeeId) {
        List<LeaveApplication> applications = leaveApplicationRepository
                .findByEmployeeIdOrderByCreateTimeDesc(employeeId);
        List<LeaveApplicationDTO> dtoList = applications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    @Override
    public Result<PageResult<LeaveApplicationDTO>> getByEmployeeIdPage(Long employeeId, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
        Page<LeaveApplication> page = leaveApplicationRepository
                .findByEmployeeIdOrderByCreateTimeDesc(employeeId, pageable);

        List<LeaveApplicationDTO> dtoList = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return Result.success(PageResult.of(dtoList, page.getTotalElements(), pageNum, pageSize));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<LeaveApplication> approve(Long id, Long approverId, String status, String remark) {
        Optional<LeaveApplication> appOpt = leaveApplicationRepository.findById(id);
        if (!appOpt.isPresent()) {
            return Result.error("Application not found");
        }

        LeaveApplication app = appOpt.get();
        if (!STATUS_PENDING.equals(app.getStatus())) {
            return Result.error("Application already processed");
        }

        app.setStatus(status);
        app.setApproverId(approverId);
        app.setApproveTime(LocalDateTime.now());
        app.setApproveRemark(remark);

        if (STATUS_APPROVED.equals(status)) {
            updateLeaveBalance(app.getEmployeeId(), app.getLeaveType(), app.getDays());
        }

        return Result.success(leaveApplicationRepository.save(app));
    }

    @Override
    public Result<LeaveBalanceDTO> getBalance(Long employeeId) {
        int currentYear = LocalDate.now().getYear();
        Optional<LeaveBalance> balanceOpt = leaveBalanceRepository
                .findByEmployeeIdAndYear(employeeId, currentYear);

        LeaveBalanceDTO dto = new LeaveBalanceDTO();
        dto.setEmployeeId(employeeId);

        if (balanceOpt.isPresent()) {
            LeaveBalance balance = balanceOpt.get();
            dto.setAnnualLeave(balance.getAnnualLeave());
            dto.setAnnualUsed(balance.getAnnualUsed());
            dto.setAnnualRemaining(balance.getAnnualLeave() - balance.getAnnualUsed());
            dto.setSickLeave(balance.getSickLeave());
            dto.setSickUsed(balance.getSickUsed());
            dto.setSickRemaining(balance.getSickLeave() - balance.getSickUsed());
            dto.setPersonalUsed(balance.getPersonalUsed());
        } else {
            dto.setAnnualLeave(10);
            dto.setAnnualUsed(0);
            dto.setAnnualRemaining(10);
            dto.setSickLeave(5);
            dto.setSickUsed(0);
            dto.setSickRemaining(5);
            dto.setPersonalUsed(0);
        }

        return Result.success(dto);
    }

    private Result<Void> checkBalance(Long employeeId, String leaveType, int days) {
        Result<LeaveBalanceDTO> balanceResult = getBalance(employeeId);
        LeaveBalanceDTO balance = balanceResult.getData();

        if ("annual".equals(leaveType)) {
            if (balance.getAnnualRemaining() < days) {
                return Result.error("Insufficient annual leave balance. Current: " + balance.getAnnualRemaining() + " days");
            }
        } else if ("sick".equals(leaveType)) {
            if (balance.getSickRemaining() < days) {
                return Result.error("Insufficient sick leave balance. Current: " + balance.getSickRemaining() + " days");
            }
        }

        return Result.success();
    }

    private void updateLeaveBalance(Long employeeId, String leaveType, int days) {
        int currentYear = LocalDate.now().getYear();
        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeIdAndYear(employeeId, currentYear)
                .orElseGet(() -> {
                    LeaveBalance newBalance = new LeaveBalance();
                    newBalance.setEmployeeId(employeeId);
                    newBalance.setYear(currentYear);
                    newBalance.setAnnualLeave(10);
                    newBalance.setSickLeave(5);
                    return newBalance;
                });

        if ("annual".equals(leaveType)) {
            balance.setAnnualUsed(balance.getAnnualUsed() + days);
        } else if ("sick".equals(leaveType)) {
            balance.setSickUsed(balance.getSickUsed() + days);
        } else if ("personal".equals(leaveType)) {
            balance.setPersonalUsed(balance.getPersonalUsed() + days);
        }

        leaveBalanceRepository.save(balance);
    }

    private LeaveApplicationDTO convertToDTO(LeaveApplication app) {
        LeaveApplicationDTO dto = new LeaveApplicationDTO();
        dto.setId(app.getId());
        dto.setEmployeeId(app.getEmployeeId());
        dto.setLeaveType(app.getLeaveType());
        dto.setLeaveTypeName(getLeaveTypeName(app.getLeaveType()));
        dto.setStartDate(app.getStartDate());
        dto.setEndDate(app.getEndDate());
        dto.setDays(app.getDays());
        dto.setReason(app.getReason());
        dto.setEmergencyContact(app.getEmergencyContact());
        dto.setIsEmergency(app.getIsEmergency());
        dto.setStatus(app.getStatus());
        dto.setStatusName(getStatusName(app.getStatus()));
        dto.setApproverId(app.getApproverId());
        dto.setApproveTime(app.getApproveTime());
        dto.setApproveRemark(app.getApproveRemark());
        dto.setCreateTime(app.getCreateTime());

        employeeRepository.findById(app.getEmployeeId())
                .ifPresent(emp -> dto.setEmployeeName(emp.getName()));

        if (app.getApproverId() != null) {
            employeeRepository.findById(app.getApproverId())
                    .ifPresent(approver -> dto.setApproverName(approver.getName()));
        }

        return dto;
    }

    private String getLeaveTypeName(String type) {
        switch (type) {
            case "annual":
                return "Annual Leave";
            case "sick":
                return "Sick Leave";
            case "personal":
                return "Personal Leave";
            case "marriage":
                return "Marriage Leave";
            case "maternity":
                return "Maternity Leave";
            case "funeral":
                return "Funeral Leave";
            default:
                return type;
        }
    }

    private String getStatusName(String status) {
        switch (status) {
            case STATUS_PENDING:
                return "Pending";
            case STATUS_APPROVED:
                return "Approved";
            case STATUS_REJECTED:
                return "Rejected";
            case STATUS_CANCELLED:
                return "Cancelled";
            default:
                return status;
        }
    }
}
