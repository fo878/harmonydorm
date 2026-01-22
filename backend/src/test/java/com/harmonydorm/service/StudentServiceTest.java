package com.harmonydorm.service;

import com.harmonydorm.dto.CreateStudentRequest;
import com.harmonydorm.entity.Student;
import com.harmonydorm.exception.BusinessException;
import com.harmonydorm.repository.DeductionRecordRepository;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private DeductionRecordRepository recordRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    private CreateStudentRequest request;
    private Student student;

    @BeforeEach
    void setUp() {
        request = new CreateStudentRequest();
        request.setStudentId("2024001");
        request.setName("张三");
        request.setClass_("高一1班");
        request.setRole("STUDENT");

        student = new Student();
        student.setStudentId("2024001");
        student.setName("张三");
        student.setClass_("高一1班");
        student.setRole("STUDENT");
    }

    @Test
    void shouldCreateStudentSuccessfully() {
        // Given
        when(studentRepository.existsByStudentId("2024001")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(student);

        // When
        Student result = studentService.createStudent(request);

        // Then
        assertNotNull(result);
        assertEquals("2024001", result.getStudentId());
        assertEquals("张三", result.getName());
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    void shouldThrowExceptionWhenStudentIdExists() {
        // Given
        when(studentRepository.existsByStudentId("2024001")).thenReturn(true);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentService.createStudent(request);
        });

        assertEquals(com.harmonydorm.exception.ErrorCode.STUDENT_ALREADY_EXISTS.getCode(), exception.getCode());
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void shouldGetStudentByIdSuccessfully() {
        // Given
        when(studentRepository.findById("2024001")).thenReturn(Optional.of(student));

        // When
        Student result = studentService.getStudentById("2024001");

        // Then
        assertNotNull(result);
        assertEquals("2024001", result.getStudentId());
        verify(studentRepository, times(1)).findById("2024001");
    }

    @Test
    void shouldThrowExceptionWhenStudentNotFound() {
        // Given
        when(studentRepository.findById("2024001")).thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentService.getStudentById("2024001");
        });

        assertEquals(com.harmonydorm.exception.ErrorCode.STUDENT_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    void shouldDeleteStudentSuccessfully() {
        // Given
        when(studentRepository.findById("2024001")).thenReturn(Optional.of(student));
        when(recordRepository.countByStudentId("2024001")).thenReturn(0L);
        doNothing().when(studentRepository).delete(any(Student.class));

        // When
        studentService.deleteStudent("2024001");

        // Then
        verify(studentRepository, times(1)).delete(any(Student.class));
    }

    @Test
    void shouldThrowExceptionWhenDeletingStudentWithRecords() {
        // Given
        when(studentRepository.findById("2024001")).thenReturn(Optional.of(student));
        when(recordRepository.countByStudentId("2024001")).thenReturn(5L);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            studentService.deleteStudent("2024001");
        });

        assertEquals(com.harmonydorm.exception.ErrorCode.STUDENT_NOT_FOUND.getCode(), exception.getCode());
        verify(studentRepository, never()).delete(any(Student.class));
    }
}
