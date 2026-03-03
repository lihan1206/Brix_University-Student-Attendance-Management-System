package com.attendance.service;

import com.attendance.common.PageResult;
import com.attendance.entity.Teacher;
import com.attendance.exception.BusinessException;
import com.attendance.mapper.TeacherMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherService {
    private final TeacherMapper teacherMapper;

    public PageResult<Teacher> list(int page, int size, String keyword, String department) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Teacher::getName, keyword).or().like(Teacher::getTeacherNo, keyword));
        }
        if (StringUtils.hasText(department)) {
            wrapper.like(Teacher::getDepartment, department);
        }
        wrapper.orderByDesc(Teacher::getCreatedAt);
        Page<Teacher> pageObj = new Page<>(page, size);
        teacherMapper.selectPage(pageObj, wrapper);
        return PageResult.of(pageObj.getTotal(), pageObj.getRecords());
    }

    public java.util.List<Teacher> listAll() {
        return teacherMapper.selectList(null);
    }

    public Teacher getById(Long id) {
        Teacher t = teacherMapper.selectById(id);
        if (t == null) throw new BusinessException("教师不存在");
        return t;
    }

    public void save(Teacher teacher) {
        Long count = teacherMapper.selectCount(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getTeacherNo, teacher.getTeacherNo())
                .ne(teacher.getId() != null, Teacher::getId, teacher.getId()));
        if (count > 0) throw new BusinessException("工号已存在：" + teacher.getTeacherNo());
        if (teacher.getId() == null) {
            teacherMapper.insert(teacher);
            log.info("添加教师: {}", teacher.getTeacherNo());
        } else {
            teacherMapper.updateById(teacher);
            log.info("修改教师: {}", teacher.getTeacherNo());
        }
    }

    public void deleteById(Long id) {
        Teacher t = getById(id);
        teacherMapper.deleteById(id);
        log.info("删除教师: {}", t.getTeacherNo());
    }
}
