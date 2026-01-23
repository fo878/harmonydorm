package com.harmonydorm.service.impl;

import com.harmonydorm.dto.ChangePasswordRequest;
import com.harmonydorm.dto.CreateStudentRequest;
import com.harmonydorm.dto.StudentStatisticsResponse;
import com.harmonydorm.dto.UpdateStudentRequest;
import com.harmonydorm.entity.Student;
import com.harmonydorm.exception.BusinessException;
import com.harmonydorm.exception.ErrorCode;
import com.harmonydorm.repository.DeductionRecordRepository;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.service.StudentService;
import com.harmonydorm.utils.PasswordUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final DeductionRecordRepository recordRepository;

    public StudentServiceImpl(StudentRepository studentRepository, DeductionRecordRepository recordRepository) {
        this.studentRepository = studentRepository;
        this.recordRepository = recordRepository;
    }

    @Override
    @Transactional
    public Student createStudent(CreateStudentRequest request) {
        // 检查学号是否已存在
        if (studentRepository.existsByStudentId(request.getStudentId())) {
            throw new BusinessException(ErrorCode.STUDENT_ALREADY_EXISTS);
        }

        Student student = new Student();
        student.setStudentId(request.getStudentId());
        student.setName(request.getName());
        student.setClass_(request.getClass_());
        student.setDormId(request.getDormId());
        student.setPhone(request.getPhone());
        student.setRole(request.getRole());
        student.setIsActive(true);

        // 设置密码，如果未提供则使用学号后6位
        String password = request.getPassword();
        if (password == null || password.isEmpty()) {
            String studentId = request.getStudentId();
            password = studentId.length() >= 6 ? studentId.substring(studentId.length() - 6) : studentId;
        }
        student.setPassword(PasswordUtil.encode(password));

        return studentRepository.save(student);
    }

    @Override
    @Transactional
    public List<Student> batchCreateStudents(List<CreateStudentRequest> requests) {
        return requests.stream()
                .map(this::createStudent)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Student updateStudent(String studentId, UpdateStudentRequest request) {
        Student student = getStudentById(studentId);

        if (request.getName() != null) {
            student.setName(request.getName());
        }
        if (request.getClass_() != null) {
            student.setClass_(request.getClass_());
        }
        if (request.getDormId() != null) {
            student.setDormId(request.getDormId());
        }
        if (request.getPhone() != null) {
            student.setPhone(request.getPhone());
        }
        if (request.getRole() != null) {
            student.setRole(request.getRole());
        }
        if (request.getIsActive() != null) {
            student.setIsActive(request.getIsActive());
        }

        return studentRepository.save(student);
    }

    @Override
    @Transactional
    public void deleteStudent(String studentId) {
        Student student = getStudentById(studentId);

        // 检查是否有扣分记录
        Long recordCount = recordRepository.countByStudentId(studentId);
        if (recordCount > 0) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_FOUND, "该学生存在扣分记录，无法删除");
        }

        studentRepository.delete(student);
    }

    @Override
    public Student getStudentById(String studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));
    }

    @Override
    public Page<Student> getStudents(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }

    @Override
    public List<Student> getStudentsByClass(String class_) {
        return studentRepository.findByClass_(class_);
    }

    @Override
    public List<Student> getStudentsByDorm(Integer dormId) {
        return studentRepository.findByDormId(dormId);
    }

    public List<Student> getStudentsByRole(String role) {
        return studentRepository.findByRole(role);
    }

    @Override
    public Page<Student> getStudentsByRole(String role, Pageable pageable) {
        return studentRepository.findAllByRole(role, pageable);
    }

    @Override
    public List<Student> searchStudents(String keyword) {
        // 简单实现：分别按学号和姓名查询，然后合并去重
        List<Student> byId = studentRepository.findByStudentId(keyword)
                .map(List::of)
                .orElse(List.of());

        // 由于 JPA 没有直接的模糊查询方法，这里简化处理
        // 实际使用时可以添加 @Query 方法或使用 Specification
        return byId;
    }

    @Override
    public StudentStatisticsResponse getStudentStatistics(String studentId) {
        Student student = getStudentById(studentId);

        Long totalDeductions = recordRepository.countByStudentId(studentId);
        Long totalPoints = recordRepository.sumPointsByStudentId(studentId);

        StudentStatisticsResponse response = new StudentStatisticsResponse();
        response.setStudentId(student.getStudentId());
        response.setName(student.getName());
        response.setClass_(student.getClass_());
        response.setTotalDeductions(totalDeductions);
        response.setTotalPoints(totalPoints);
        // 排名功能需要更复杂的查询，这里暂时设置为 null
        response.setClassRank(null);
        response.setDormRank(null);

        return response;
    }

    @Override
    @Transactional
    public void changePassword(String studentId, ChangePasswordRequest request) {
        Student student = getStudentById(studentId);

        // 验证旧密码
        if (!PasswordUtil.matches(request.getOldPassword(), student.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_PASSWORD, "旧密码错误");
        }

        // 设置新密码
        student.setPassword(PasswordUtil.encode(request.getNewPassword()));
        studentRepository.save(student);
    }

    @Override
    @Transactional
    public void resetPassword(String studentId) {
        Student student = getStudentById(studentId);

        // 重置为学号后6位
        String newPassword = studentId.length() >= 6 ? studentId.substring(studentId.length() - 6) : studentId;
        student.setPassword(PasswordUtil.encode(newPassword));
        studentRepository.save(student);
    }
}
