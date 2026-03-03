package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("courses")
public class Course {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String courseNo;
    private String courseName;
    private Long teacherId;
    private String classTime;
    private String location;
    private BigDecimal credits;
    private String semester;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
