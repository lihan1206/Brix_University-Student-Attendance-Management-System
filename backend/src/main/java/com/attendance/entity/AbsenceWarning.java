package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("absence_warnings")
public class AbsenceWarning {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long courseId;
    private String warningType;
    private Integer count;
    private Integer threshold;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
