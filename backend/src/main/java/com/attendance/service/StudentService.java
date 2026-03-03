package com.attendance.service;

import com.attendance.common.PageResult;
import com.attendance.entity.Student;
import com.attendance.exception.BusinessException;
import com.attendance.mapper.StudentMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentMapper studentMapper;

    public PageResult<Student> list(int page, int size, String keyword, String major, String className) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Student::getName, keyword).or().like(Student::getStudentNo, keyword));
        }
        if (StringUtils.hasText(major)) {
            wrapper.like(Student::getMajor, major);
        }
        if (StringUtils.hasText(className)) {
            wrapper.like(Student::getClassName, className);
        }
        wrapper.orderByDesc(Student::getCreatedAt);
        Page<Student> pageObj = new Page<>(page, size);
        studentMapper.selectPage(pageObj, wrapper);
        return PageResult.of(pageObj.getTotal(), pageObj.getRecords());
    }

    public Student getById(Long id) {
        Student s = studentMapper.selectById(id);
        if (s == null) throw new BusinessException("学生不存在");
        return s;
    }

    public Student getByUserId(Long userId) {
        return studentMapper.selectOne(new LambdaQueryWrapper<Student>()
                .eq(Student::getUserId, userId));
    }

    public void save(Student student) {
        // 学号唯一性检查
        Long count = studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, student.getStudentNo())
                .ne(student.getId() != null, Student::getId, student.getId()));
        if (count > 0) throw new BusinessException("学号已存在：" + student.getStudentNo());
        if (student.getId() == null) {
            studentMapper.insert(student);
            log.info("添加学生: {}", student.getStudentNo());
        } else {
            studentMapper.updateById(student);
            log.info("修改学生: {}", student.getStudentNo());
        }
    }

    public void deleteById(Long id) {
        Student s = getById(id);
        studentMapper.deleteById(id);
        log.info("删除学生: {}", s.getStudentNo());
    }
}
