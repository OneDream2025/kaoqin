package com.attendance.mapper;

import com.attendance.entity.CheckinRecord;
import com.attendance.vo.CheckinRecordVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 打卡记录Mapper接口
 *
 * @author attendance-system
 * @date 2026-03-20
 */
@Mapper
public interface CheckinRecordMapper extends BaseMapper<CheckinRecord> {

    /**
     * 查询员工某日的打卡记录
     *
     * @param employeeId 员工ID
     * @param checkinDate 打卡日期
     * @return 打卡记录
     */
    @Select("SELECT * FROM checkin_record WHERE employee_id = #{employeeId} AND checkin_date = #{checkinDate} AND deleted = 0")
    CheckinRecord selectByEmployeeAndDate(@Param("employeeId") Long employeeId, @Param("checkinDate") LocalDate checkinDate);

    /**
     * 查询员工打卡历史记录
     *
     * @param employeeId 员工ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 打卡记录列表
     */
    @Select("SELECT r.*, e.name as employee_name FROM checkin_record r " +
            "LEFT JOIN employee e ON r.employee_id = e.id " +
            "WHERE r.employee_id = #{employeeId} " +
            "AND r.checkin_date BETWEEN #{startDate} AND #{endDate} " +
            "AND r.deleted = 0 " +
            "ORDER BY r.checkin_date DESC")
    List<CheckinRecordVo> selectHistoryList(@Param("employeeId") Long employeeId,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate);

    /**
     * 统计员工考勤数据
     *
     * @param employeeId 员工ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计数据
     */
    @Select("SELECT " +
            "SUM(CASE WHEN checkin_status = 'normal' AND (checkout_status = 'normal' OR checkout_status IS NULL) THEN 1 ELSE 0 END) as normal_count, " +
            "SUM(CASE WHEN checkin_status = 'late' THEN 1 ELSE 0 END) as late_count, " +
            "SUM(CASE WHEN checkout_status = 'early' THEN 1 ELSE 0 END) as early_count " +
            "FROM checkin_record " +
            "WHERE employee_id = #{employeeId} " +
            "AND checkin_date BETWEEN #{startDate} AND #{endDate} " +
            "AND deleted = 0")
    java.util.Map<String, Object> selectStatistics(@Param("employeeId") Long employeeId,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);
}
