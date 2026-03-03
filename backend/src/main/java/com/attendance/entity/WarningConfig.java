package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("warning_configs")
public class WarningConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long courseId;
    private Integer absenceThreshold;
    private Integer lateThreshold;
    private Integer enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
