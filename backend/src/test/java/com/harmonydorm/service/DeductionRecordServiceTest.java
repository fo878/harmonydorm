package com.harmonydorm.service;

import com.harmonydorm.dto.CreateRecordRequest;
import com.harmonydorm.entity.DeductionRecord;
import com.harmonydorm.entity.DeductionRule;
import com.harmonydorm.entity.Student;
import com.harmonydorm.exception.BusinessException;
import com.harmonydorm.repository.DeductionRecordRepository;
import com.harmonydorm.repository.DeductionRuleRepository;
import com.harmonydorm.repository.StudentRepository;
import com.harmonydorm.service.impl.DeductionRecordServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeductionRecordServiceTest {

    @Mock
    private DeductionRecordRepository recordRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private DeductionRuleRepository ruleRepository;

    @InjectMocks
    private DeductionRecordServiceImpl recordService;

    private CreateRecordRequest request;
    private Student student;
    private DeductionRule rule;

    @BeforeEach
    void setUp() {
        request = new CreateRecordRequest();
        request.setStudentId("2024001");
        request.setRuleId(1);
        request.setDeductionDate(LocalDate.now());
        request.setPoints(2);
        request.setRemarks("测试备注");

        student = new Student();
        student.setStudentId("2024001");
        student.setName("张三");
        student.setClass_("高一1班");

        rule = new DeductionRule();
        rule.setRuleId(1);
        rule.setCategory("内务卫生");
        rule.setItemName("被子叠放不合格");
        rule.setPoints(2);
        rule.setIsActive(true);
    }

    @Test
    void shouldCreateRecordSuccessfully() {
        // Given
        when(studentRepository.findById("2024001")).thenReturn(Optional.of(student));
        when(ruleRepository.findById(1)).thenReturn(Optional.of(rule));
        when(recordRepository.save(any(DeductionRecord.class))).thenReturn(new DeductionRecord());

        // When
        DeductionRecord result = recordService.createRecord(request, "admin");

        // Then
        assertNotNull(result);
        verify(recordRepository, times(1)).save(any(DeductionRecord.class));
    }

    @Test
    void shouldThrowExceptionWhenStudentNotFound() {
        // Given
        when(studentRepository.findById("2024001")).thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            recordService.createRecord(request, "admin");
        });

        assertEquals(com.harmonydorm.exception.ErrorCode.STUDENT_NOT_FOUND.getCode(), exception.getCode());
        verify(recordRepository, never()).save(any(DeductionRecord.class));
    }

    @Test
    void shouldThrowExceptionWhenRuleNotFound() {
        // Given
        when(studentRepository.findById("2024001")).thenReturn(Optional.of(student));
        when(ruleRepository.findById(1)).thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            recordService.createRecord(request, "admin");
        });

        assertEquals(com.harmonydorm.exception.ErrorCode.RULE_NOT_FOUND.getCode(), exception.getCode());
        verify(recordRepository, never()).save(any(DeductionRecord.class));
    }

    @Test
    void shouldThrowExceptionWhenRuleIsInactive() {
        // Given
        rule.setIsActive(false);
        when(studentRepository.findById("2024001")).thenReturn(Optional.of(student));
        when(ruleRepository.findById(1)).thenReturn(Optional.of(rule));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            recordService.createRecord(request, "admin");
        });

        assertEquals(com.harmonydorm.exception.ErrorCode.RULE_NOT_FOUND.getCode(), exception.getCode());
        verify(recordRepository, never()).save(any(DeductionRecord.class));
    }

    @Test
    void shouldGetTodayStatistics() {
        // Given
        when(recordRepository.findByDeductionDate(any(LocalDate.class))).thenReturn(java.util.List.of());
        when(recordRepository.countByRuleGroupByDate(any(LocalDate.class))).thenReturn(java.util.List.of());

        // When
        var result = recordService.getTodayStatistics();

        // Then
        assertNotNull(result);
        assertNotNull(result.getDate());
        verify(recordRepository, times(1)).findByDeductionDate(any(LocalDate.class));
    }
}
