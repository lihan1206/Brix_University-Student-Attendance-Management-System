package com.attendance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("counselor_notes")
public class CounselorNote {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long warningId;
    private Long studentId;
    private String counselorName;
    private LocalDate interviewDate;
    private String content;
    private String result;
    private LocalDateTime createdAt;
}
