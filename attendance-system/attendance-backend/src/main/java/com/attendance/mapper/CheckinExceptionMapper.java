package com.attendance.mapper;

import com.attendance.entity.CheckinException;
import com.attendance.vo.CheckinExceptionVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 异常打卡处理Mapper接口
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Mapper
public interface CheckinExceptionMapper extends BaseMapper<CheckinException> {

    /**
     * 查询员工的异常打卡记录
     *
     * @param employeeId 员工ID
     * @return 异常记录列表
     */
    @Select("SELECT e.*, emp.name as employee_name, approver.name as approver_name " +
            "FROM checkin_exception e " +
            "LEFT JOIN employee emp ON e.employee_id = emp.id " +
            "LEFT JOIN employee approver ON e.approver_id = approver.id " +
            "WHERE e.employee_id = #{employeeId} " +
            "AND e.deleted = 0 " +
            "ORDER BY e.create_time DESC")
    List<CheckinExceptionVo> selectByEmployeeId(@Param("employeeId") Long employeeId);

    /**
     * 查询所有异常打卡记录
     *
     * @param status 处理状态
     * @return 异常记录列表
     */
    @Select("SELECT e.*, emp.name as employee_name, approver.name as approver_name " +
            "FROM checkin_exception e " +
            "LEFT JOIN employee emp ON e.employee_id = emp.id " +
            "LEFT JOIN employee approver ON e.approver_id = approver.id " +
            "WHERE (#{status} IS NULL OR e.status = #{status}) " +
            "AND e.deleted = 0 " +
            "ORDER BY e.create_time DESC")
    List<CheckinExceptionVo> selectAll(@Param("status") String status);

    /**
     * 根据ID查询异常记录详情
     *
     * @param id 记录ID
     * @return 异常记录
     */
    @Select("SELECT e.*, emp.name as employee_name, approver.name as approver_name " +
            "FROM checkin_exception e " +
            "LEFT JOIN employee emp ON e.employee_id = emp.id " +
            "LEFT JOIN employee approver ON e.approver_id = approver.id " +
            "WHERE e.id = #{id} AND e.deleted = 0")
    CheckinExceptionVo selectDetailById(@Param("id") Long id);
}
