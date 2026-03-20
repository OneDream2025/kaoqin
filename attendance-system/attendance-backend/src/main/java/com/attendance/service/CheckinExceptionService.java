package com.attendance.service;

import com.attendance.dto.CheckinExceptionApprovalRequest;
import com.attendance.dto.CheckinExceptionRequest;
import com.attendance.dto.CheckinExceptionUpdateRequest;
import com.attendance.entity.CheckinException;
import com.attendance.vo.CheckinExceptionVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 异常打卡处理Service接口
 *
 * @author attendance-system
 * @date 2026-03-20
 */
public interface CheckinExceptionService extends IService<CheckinException> {

    /**
     * 创建异常打卡申请
     *
     * @param request 请求DTO
     * @return 异常记录
     */
    CheckinException createException(CheckinExceptionRequest request);

    /**
     * 更新异常打卡申请
     *
     * @param request 请求DTO
     * @return 异常记录
     */
    CheckinException updateException(CheckinExceptionUpdateRequest request);

    /**
     * 删除异常打卡申请
     *
     * @param id 记录ID
     * @param employeeId 员工ID（用于权限校验）
     */
    void deleteException(Long id, Long employeeId);

    /**
     * 审批异常打卡申请
     *
     * @param request 审批请求
     * @return 异常记录
     */
    CheckinException approveException(CheckinExceptionApprovalRequest request);

    /**
     * 获取员工的异常打卡记录
     *
     * @param employeeId 员工ID
     * @return 异常记录列表
     */
    List<CheckinExceptionVo> getEmployeeExceptions(Long employeeId);

    /**
     * 获取异常打卡详情
     *
     * @param id 记录ID
     * @return 异常记录VO
     */
    CheckinExceptionVo getExceptionDetail(Long id);

    /**
     * 获取所有异常打卡记录
     *
     * @param status 处理状态
     * @return 异常记录列表
     */
    List<CheckinExceptionVo> getAllExceptions(String status);
}
