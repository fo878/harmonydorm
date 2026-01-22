package com.harmonydorm.service;

import com.harmonydorm.dto.LoginRequest;
import com.harmonydorm.dto.LoginResponse;
import com.harmonydorm.entity.Student;
import com.harmonydorm.exception.BusinessException;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.service.impl.AuthServiceImpl;
import com.harmonydorm.utils.JwtUtil;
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
class AuthServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    private LoginRequest loginRequest;
    private Student student;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setStudentId("admin");
        loginRequest.setPassword("admin123");

        student = new Student();
        student.setStudentId("admin");
        student.setName("系统管理员");
        student.setRole("ADMIN");
        student.setIsActive(true);
        student.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMye"); // BCrypt encrypted "admin123"
    }

    @Test
    void shouldLoginSuccessfully() {
        // Given
        when(studentRepository.findByStudentIdAndPassword("admin", any()))
                .thenReturn(Optional.of(student));
        when(jwtUtil.generateToken(any(), any(), any())).thenReturn("jwt-token");

        // When
        LoginResponse response = authService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertNotNull(response.getUser());
        assertEquals("admin", response.getUser().getStudentId());
        verify(jwtUtil, times(1)).generateToken(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        when(studentRepository.findByStudentIdAndPassword("admin", any()))
                .thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(loginRequest);
        });

        assertEquals(com.harmonydorm.exception.ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
        verify(jwtUtil, never()).generateToken(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionWhenUserIsInactive() {
        // Given
        student.setIsActive(false);
        when(studentRepository.findByStudentIdAndPassword("admin", any()))
                .thenReturn(Optional.of(student));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(loginRequest);
        });

        assertEquals(com.harmonydorm.exception.ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
        verify(jwtUtil, never()).generateToken(any(), any(), any());
    }
}
