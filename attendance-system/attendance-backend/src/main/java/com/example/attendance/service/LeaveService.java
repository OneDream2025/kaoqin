package com.example.attendance.service;

import com.example.attendance.dto.LeaveApplicationDTO;
import com.example.attendance.entity.LeaveApplication;
import com.example.attendance.entity.LeaveBalance;
import com.example.attendance.repository.LeaveApplicationRepository;
import com.example.attendance.repository.LeaveBalanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class LeaveService {
    
    @Autowired
    private LeaveApplicationRepository leaveApplicationRepository;
    
    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;
    
    /**
     * 获取假期余额
     */
    public LeaveBalance getLeaveBalance(Long employeeId) {
        Integer currentYear = LocalDate.now().getYear();
        Optional<LeaveBalance> balance = leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, currentYear);
        
        if (balance.isPresent()) {
            return balance.get();
        }
        
        // 如果没有余额记录，创建默认记录
        LeaveBalance newBalance = new LeaveBalance();
        newBalance.setEmployeeId(employeeId);
        newBalance.setYear(currentYear);
        newBalance.setAnnualLeave(5);
        newBalance.setSickLeave(3);
        newBalance.setPersonalLeaveUsed(0);
        newBalance.setMarriageLeave(3);
        newBalance.setMaternityLeave(98);
        newBalance.setFuneralLeave(3);
        return leaveBalanceRepository.save(newBalance);
    }
    
    /**
     * 提交请假申请
     */
    @Transactional
    public LeaveApplication applyLeave(LeaveApplicationDTO dto) {
        // 计算请假天数
        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        
        // 检查假期余额
        LeaveBalance balance = getLeaveBalance(dto.getEmployeeId());
        boolean hasEnoughBalance = checkLeaveBalance(balance, dto.getLeaveType(), (int) days);
        
        if (!hasEnoughBalance) {
            throw new RuntimeException("假期余额不足");
        }
        
        LeaveApplication application = new LeaveApplication();
        application.setEmployeeId(dto.getEmployeeId());
        application.setLeaveType(dto.getLeaveType());
        application.setStartDate(dto.getStartDate());
        application.setEndDate(dto.getEndDate());
        application.setDays((int) days);
        application.setReason(dto.getReason());
        application.setEmergencyContact(dto.getEmergencyContact());
        application.setIsEmergency(dto.getIsEmergency());
        
        return leaveApplicationRepository.save(application);
    }
    
    /**
     * 获取请假申请列表
     */
    public List<LeaveApplication> getLeaveApplications(Long employeeId) {
        return leaveApplicationRepository.findByEmployeeIdOrderByCreateTimeDesc(employeeId);
    }
    
    /**
     * 撤销请假申请
     */
    @Transactional
    public void cancelApplication(Long applicationId) {
        Optional<LeaveApplication> applicationOpt = leaveApplicationRepository.findById(applicationId);
        if (!applicationOpt.isPresent()) {
            throw new RuntimeException("Application record not found");
        }
        
        LeaveApplication application = applicationOpt.get();
        if (!"pending".equals(application.getStatus())) {
            throw new RuntimeException("Can only cancel pending applications");
        }
        
        application.setStatus("cancelled");
        leaveApplicationRepository.save(application);
    }
    
    /**
     * 审批请假申请
     */
    @Transactional
    public LeaveApplication approveApplication(Long applicationId, String status, String remark, Long approverId) {
        Optional<LeaveApplication> applicationOpt = leaveApplicationRepository.findById(applicationId);
        if (!applicationOpt.isPresent()) {
            throw new RuntimeException("Application record not found");
        }
        
        LeaveApplication application = applicationOpt.get();
        if (!"pending".equals(application.getStatus())) {
            throw new RuntimeException("Application has already been processed");
        }
        
        application.setStatus(status);
        application.setApprovalRemark(remark);
        application.setApproverId(approverId);
        application.setApprovalTime(java.time.LocalDateTime.now());
        
        // 如果批准，扣除假期余额
        if ("approved".equals(status)) {
            deductLeaveBalance(application);
        }
        
        return leaveApplicationRepository.save(application);
    }
    
    /**
     * 检查假期余额
     */
    private boolean checkLeaveBalance(LeaveBalance balance, String leaveType, int days) {
        switch (leaveType) {
            case "annual":
                return balance.getAnnualLeave() >= days;
            case "sick":
                return balance.getSickLeave() >= days;
            case "personal":
                return true;
            case "marriage":
                return balance.getMarriageLeave() >= days;
            case "maternity":
                return balance.getMaternityLeave() >= days;
            case "funeral":
                return balance.getFuneralLeave() >= days;
            default:
                return false;
        }
    }
    
    /**
     * 扣除假期余额
     */
    private void deductLeaveBalance(LeaveApplication application) {
        LeaveBalance balance = getLeaveBalance(application.getEmployeeId());
        
        switch (application.getLeaveType()) {
            case "annual":
                balance.setAnnualLeave(balance.getAnnualLeave() - application.getDays());
                break;
            case "sick":
                balance.setSickLeave(balance.getSickLeave() - application.getDays());
                break;
            case "personal":
                balance.setPersonalLeaveUsed(balance.getPersonalLeaveUsed() + application.getDays());
                break;
            case "marriage":
                balance.setMarriageLeave(balance.getMarriageLeave() - application.getDays());
                break;
            case "maternity":
                balance.setMaternityLeave(balance.getMaternityLeave() - application.getDays());
                break;
            case "funeral":
                balance.setFuneralLeave(balance.getFuneralLeave() - application.getDays());
                break;
        }
        
        leaveBalanceRepository.save(balance);
    }
}
