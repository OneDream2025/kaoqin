package com.attendance.service.impl;

import com.attendance.dto.CheckinExceptionApprovalRequest;
import com.attendance.dto.CheckinExceptionRequest;
import com.attendance.dto.CheckinExceptionUpdateRequest;
import com.attendance.entity.CheckinException;
import com.attendance.entity.Employee;
import com.attendance.enums.ExceptionStatusEnum;
import com.attendance.exception.BusinessException;
import com.attendance.mapper.CheckinExceptionMapper;
import com.attendance.service.CheckinExceptionService;
import com.attendance.service.EmployeeService;
import com.attendance.vo.CheckinExceptionVo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 异常打卡处理Service实现类
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Slf4j
@Service
public class CheckinExceptionServiceImpl extends ServiceImpl<CheckinExceptionMapper, CheckinException>
        implements CheckinExceptionService {

    @Autowired
    private EmployeeService employeeService;

    private static final Map<String, String> EXCEPTION_TYPE_MAP = new HashMap<>();

    static {
        EXCEPTION_TYPE_MAP.put("late", "迟到");
        EXCEPTION_TYPE_MAP.put("early", "早退");
        EXCEPTION_TYPE_MAP.put("forget_checkin", "忘记打卡");
        EXCEPTION_TYPE_MAP.put("forget_checkout", "忘记下班打卡");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinException createException(CheckinExceptionRequest request) {
        // 验证员工
        Employee employee = employeeService.validateEmployee(request.getEmployeeId());

        // 验证异常类型
        if (!EXCEPTION_TYPE_MAP.containsKey(request.getExceptionType())) {
            throw new BusinessException("无效的异常类型");
        }

        // 创建异常记录
        CheckinException exception = new CheckinException();
        exception.setEmployeeId(request.getEmployeeId());
        exception.setExceptionDate(request.getExceptionDate());
        exception.setExceptionType(request.getExceptionType());
        exception.setShouldCheckTime(request.getShouldCheckTime());
        exception.setActualCheckTime(request.getActualCheckTime());
        exception.setReason(request.getReason());
        exception.setProofMaterial(request.getProofMaterial());
        exception.setStatus(ExceptionStatusEnum.PENDING.getCode());
        exception.setCreateTime(LocalDateTime.now());
        exception.setUpdateTime(LocalDateTime.now());
        exception.setDeleted(0);

        save(exception);

        log.info("员工[{}]提交异常打卡申请，类型：{}，日期：{}",
                employee.getName(), request.getExceptionType(), request.getExceptionDate());

        return exception;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinException updateException(CheckinExceptionUpdateRequest request) {
        // 查询异常记录
        CheckinException exception = getById(request.getId());
        if (exception == null || exception.getDeleted() == 1) {
            throw new BusinessException("异常记录不存在");
        }

        // 只能修改待处理的记录
        if (!ExceptionStatusEnum.PENDING.getCode().equals(exception.getStatus())) {
            throw new BusinessException("只能修改待处理的异常记录");
        }

        // 更新字段
        if (request.getExceptionType() != null) {
            if (!EXCEPTION_TYPE_MAP.containsKey(request.getExceptionType())) {
                throw new BusinessException("无效的异常类型");
            }
            exception.setExceptionType(request.getExceptionType());
        }
        if (request.getShouldCheckTime() != null) {
            exception.setShouldCheckTime(request.getShouldCheckTime());
        }
        if (request.getActualCheckTime() != null) {
            exception.setActualCheckTime(request.getActualCheckTime());
        }
        if (request.getReason() != null) {
            exception.setReason(request.getReason());
        }
        if (request.getProofMaterial() != null) {
            exception.setProofMaterial(request.getProofMaterial());
        }

        exception.setUpdateTime(LocalDateTime.now());
        updateById(exception);

        log.info("更新异常打卡申请，ID：{}" , request.getId());

        return exception;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteException(Long id, Long employeeId) {
        // 查询异常记录
        CheckinException exception = getById(id);
        if (exception == null || exception.getDeleted() == 1) {
            throw new BusinessException("异常记录不存在");
        }

        // 只能删除自己的记录
        if (!exception.getEmployeeId().equals(employeeId)) {
            throw new BusinessException("无权删除该异常记录");
        }

        // 只能删除待处理的记录
        if (!ExceptionStatusEnum.PENDING.getCode().equals(exception.getStatus())) {
            throw new BusinessException("只能删除待处理的异常记录");
        }

        // 逻辑删除
        exception.setDeleted(1);
        exception.setUpdateTime(LocalDateTime.now());
        updateById(exception);

        log.info("删除异常打卡申请，ID：{}" , id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinException approveException(CheckinExceptionApprovalRequest request) {
        // 查询异常记录
        CheckinException exception = getById(request.getId());
        if (exception == null || exception.getDeleted() == 1) {
            throw new BusinessException("异常记录不存在");
        }

        // 只能审批待处理的记录
        if (!ExceptionStatusEnum.PENDING.getCode().equals(exception.getStatus())) {
            throw new BusinessException("该异常记录已处理");
        }

        // 验证审批状态
        if (!ExceptionStatusEnum.APPROVED.getCode().equals(request.getStatus())
                && !ExceptionStatusEnum.REJECTED.getCode().equals(request.getStatus())) {
            throw new BusinessException("无效的审批状态");
        }

        // 更新审批信息
        exception.setStatus(request.getStatus());
        exception.setApproverId(request.getApproverId());
        exception.setApprovalComment(request.getApprovalComment());
        exception.setApprovalTime(LocalDateTime.now());
        exception.setUpdateTime(LocalDateTime.now());

        updateById(exception);

        log.info("审批异常打卡申请，ID：{}，状态：{}，审批人：{}",
                request.getId(), request.getStatus(), request.getApproverId());

        return exception;
    }

    @Override
    public List<CheckinExceptionVo> getEmployeeExceptions(Long employeeId) {
        return baseMapper.selectByEmployeeId(employeeId);
    }

    @Override
    public CheckinExceptionVo getExceptionDetail(Long id) {
        CheckinExceptionVo vo = baseMapper.selectDetailById(id);
        if (vo != null) {
            vo.setExceptionTypeDesc(EXCEPTION_TYPE_MAP.get(vo.getExceptionType()));
            ExceptionStatusEnum statusEnum = ExceptionStatusEnum.getByCode(vo.getStatus());
            if (statusEnum != null) {
                vo.setStatusDesc(statusEnum.getDesc());
            }
        }
        return vo;
    }

    @Override
    public List<CheckinExceptionVo> getAllExceptions(String status) {
        List<CheckinExceptionVo> list = baseMapper.selectAll(status);
        for (CheckinExceptionVo vo : list) {
            vo.setExceptionTypeDesc(EXCEPTION_TYPE_MAP.get(vo.getExceptionType()));
            ExceptionStatusEnum statusEnum = ExceptionStatusEnum.getByCode(vo.getStatus());
            if (statusEnum != null) {
                vo.setStatusDesc(statusEnum.getDesc());
            }
        }
        return list;
    }
}
