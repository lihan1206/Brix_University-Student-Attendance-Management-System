package com.attendance.controller;

import com.attendance.common.PageResult;
import com.attendance.common.Result;
import com.attendance.entity.Student;
import com.attendance.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;

    /** 学生查询自己的学生档案（用 JWT userId 关联） */
    @GetMapping("/me")
    public Result<Student> getMe(Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        Student student = studentService.getByUserId(userId);
        return Result.success(student);
    }

    @GetMapping
    public Result<PageResult<Student>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String className) {
        return Result.success(studentService.list(page, size, keyword, major, className));
    }

    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        return Result.success(studentService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Student student) {
        studentService.save(student);
        return Result.success("添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Student student) {
        student.setId(id);
        studentService.save(student);
        return Result.success("修改成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.deleteById(id);
        return Result.success("删除成功", null);
    }
}
