package com.harmonydorm.service;

import com.harmonydorm.dto.ChangePasswordRequest;
import com.harmonydorm.dto.CreateStudentRequest;
import com.harmonydorm.dto.StudentStatisticsResponse;
import com.harmonydorm.dto.UpdateStudentRequest;
import com.harmonydorm.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StudentService {

    Student createStudent(CreateStudentRequest request);

    List<Student> batchCreateStudents(List<CreateStudentRequest> requests);

    Student updateStudent(String studentId, UpdateStudentRequest request);

    void deleteStudent(String studentId);

    Student getStudentById(String studentId);

    Page<Student> getStudents(Pageable pageable);

    Page<Student> getStudentsByRole(String role, Pageable pageable);

    List<Student> getStudentsByClass(String class_);

    List<Student> getStudentsByDorm(Integer dormId);

    List<Student> searchStudents(String keyword);

    StudentStatisticsResponse getStudentStatistics(String studentId);

    void changePassword(String studentId, ChangePasswordRequest request);

    void resetPassword(String studentId);
}
