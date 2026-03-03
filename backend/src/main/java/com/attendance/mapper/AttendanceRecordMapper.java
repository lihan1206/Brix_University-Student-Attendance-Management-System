package com.attendance.mapper;

import com.attendance.entity.AttendanceRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AttendanceRecordMapper extends BaseMapper<AttendanceRecord> {

    IPage<Map<String, Object>> selectPageWithDetail(Page<Map<String, Object>> page,
                                                     @Param("studentId") Long studentId,
                                                     @Param("courseId") Long courseId,
                                                     @Param("status") String status,
                                                     @Param("startDate") String startDate,
                                                     @Param("endDate") String endDate);

    List<Map<String, Object>> selectStatsByCourse(@Param("courseId") Long courseId,
                                                   @Param("startDate") String startDate,
                                                   @Param("endDate") String endDate);

    List<Map<String, Object>> selectStatsByStudent(@Param("studentId") Long studentId,
                                                    @Param("courseId") Long courseId);
}
