package com.harmonydorm.controller;

import com.harmonydorm.dto.ApiResponse;
import com.harmonydorm.dto.ChangePasswordRequest;
import com.harmonydorm.dto.CreateStudentRequest;
import com.harmonydorm.dto.StudentStatisticsResponse;
import com.harmonydorm.dto.UpdateStudentRequest;
import com.harmonydorm.entity.Student;
import com.harmonydorm.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    /**
     * 获取学生列表（分页）
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<Page<Student>> getStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String class_,
            @RequestParam(required = false) Integer dormId,
            @RequestParam(required = false) String role) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("studentId").ascending());
        Page<Student> students;

        // 根据角色筛选
        if (role != null && !role.isEmpty()) {
            students = studentService.getStudentsByRole(role, pageable);
        } else if (class_ != null && !class_.isEmpty()) {
            List<Student> classStudents = studentService.getStudentsByClass(class_);
            // TODO: 实现班级分页查询
            students = studentService.getStudents(pageable);
        } else {
            students = studentService.getStudents(pageable);
        }

        return ApiResponse.success(students);
    }

    /**
     * 根据ID获取学生
     */
    @GetMapping("/{studentId}")
    public ApiResponse<Student> getStudentById(@PathVariable String studentId) {
        return ApiResponse.success(studentService.getStudentById(studentId));
    }

    /**
     * 搜索学生
     */
    @GetMapping("/search")
    public ApiResponse<List<Student>> searchStudents(@RequestParam String keyword) {
        return ApiResponse.success(studentService.searchStudents(keyword));
    }

    /**
     * 获取学生统计信息
     */
    @GetMapping("/{studentId}/statistics")
    public ApiResponse<StudentStatisticsResponse> getStudentStatistics(@PathVariable String studentId) {
        return ApiResponse.success(studentService.getStudentStatistics(studentId));
    }

    /**
     * 创建学生（仅管理员）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Student> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        Student student = studentService.createStudent(request);
        return ApiResponse.success("学生创建成功", student);
    }

    /**
     * 批量创建学生（仅管理员）
     */
    @PostMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<Student>> batchCreateStudents(
            @Valid @RequestBody List<CreateStudentRequest> requests) {

        List<Student> students = studentService.batchCreateStudents(requests);
        return ApiResponse.success("批量创建成功，共创建 " + students.size() + " 名学生", students);
    }

    /**
     * 更新学生（仅管理员）
     */
    @PutMapping("/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Student> updateStudent(
            @PathVariable String studentId,
            @Valid @RequestBody UpdateStudentRequest request) {

        Student student = studentService.updateStudent(studentId, request);
        return ApiResponse.success("学生信息更新成功", student);
    }

    /**
     * 删除学生（仅管理员）
     */
    @DeleteMapping("/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteStudent(@PathVariable String studentId) {
        studentService.deleteStudent(studentId);
        return ApiResponse.success("学生删除成功", null);
    }

    /**
     * 修改密码
     */
    @PostMapping("/{studentId}/change-password")
    public ApiResponse<Void> changePassword(
            @PathVariable String studentId,
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        // 只能修改自己的密码，或者是管理员
        String currentUserId = authentication.getName();
        if (!currentUserId.equals(studentId) &&
            !authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ApiResponse.error(403, "只能修改自己的密码");
        }

        studentService.changePassword(studentId, request);
        return ApiResponse.success("密码修改成功", null);
    }

    /**
     * 重置密码（仅管理员）
     */
    @PostMapping("/{studentId}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> resetPassword(@PathVariable String studentId) {
        studentService.resetPassword(studentId);
        return ApiResponse.success("密码已重置为学号后6位", null);
    }

    /**
     * 按班级查询学生
     */
    @GetMapping("/by-class/{class_}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<List<Student>> getStudentsByClass(@PathVariable String class_) {
        return ApiResponse.success(studentService.getStudentsByClass(class_));
    }

    /**
     * 按宿舍查询学生
     */
    @GetMapping("/by-dorm/{dormId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ApiResponse<List<Student>> getStudentsByDorm(@PathVariable Integer dormId) {
        return ApiResponse.success(studentService.getStudentsByDorm(dormId));
    }
}
