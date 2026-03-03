package com.attendance.service;

import com.attendance.common.PageResult;
import com.attendance.entity.Course;
import com.attendance.exception.BusinessException;
import com.attendance.mapper.CourseMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseMapper courseMapper;

    public PageResult<Course> list(int page, int size, String keyword, Long teacherId, String semester) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Course::getCourseName, keyword).or().like(Course::getCourseNo, keyword));
        }
        if (teacherId != null) wrapper.eq(Course::getTeacherId, teacherId);
        if (StringUtils.hasText(semester)) wrapper.eq(Course::getSemester, semester);
        wrapper.orderByDesc(Course::getCreatedAt);
        Page<Course> pageObj = new Page<>(page, size);
        courseMapper.selectPage(pageObj, wrapper);
        return PageResult.of(pageObj.getTotal(), pageObj.getRecords());
    }

    public List<Course> listAll() {
        return courseMapper.selectList(null);
    }

    public Course getById(Long id) {
        Course c = courseMapper.selectById(id);
        if (c == null) throw new BusinessException("课程不存在");
        return c;
    }

    public void save(Course course) {
        Long count = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getCourseNo, course.getCourseNo())
                .ne(course.getId() != null, Course::getId, course.getId()));
        if (count > 0) throw new BusinessException("课程编号已存在：" + course.getCourseNo());
        if (course.getId() == null) {
            courseMapper.insert(course);
            log.info("添加课程: {}", course.getCourseNo());
        } else {
            courseMapper.updateById(course);
            log.info("修改课程: {}", course.getCourseNo());
        }
    }

    public void deleteById(Long id) {
        Course c = getById(id);
        courseMapper.deleteById(id);
        log.info("删除课程: {}", c.getCourseNo());
    }
}
