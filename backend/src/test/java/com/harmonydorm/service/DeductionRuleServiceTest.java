package com.harmonydorm.service;

import com.harmonydorm.dto.CreateRuleRequest;
import com.harmonydorm.dto.UpdateRuleRequest;
import com.harmonydorm.entity.DeductionRule;
import com.harmonydorm.exception.BusinessException;
import com.harmonydorm.repository.DeductionRecordRepository;
import com.harmonydorm.repository.DeductionRuleRepository;
import com.harmonydorm.service.impl.DeductionRuleServiceImpl;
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
class DeductionRuleServiceTest {

    @Mock
    private DeductionRuleRepository ruleRepository;

    @Mock
    private DeductionRecordRepository recordRepository;

    @InjectMocks
    private DeductionRuleServiceImpl ruleService;

    private CreateRuleRequest createRequest;
    private UpdateRuleRequest updateRequest;
    private DeductionRule rule;

    @BeforeEach
    void setUp() {
        createRequest = new CreateRuleRequest();
        createRequest.setCategory("内务卫生");
        createRequest.setItemName("被子叠放不合格");
        createRequest.setPoints(2);
        createRequest.setDescription("被子未按规定叠放");

        updateRequest = new UpdateRuleRequest();
        updateRequest.setItemName("被子叠放不合格（更新）");
        updateRequest.setPoints(3);

        rule = new DeductionRule();
        rule.setRuleId(1);
        rule.setCategory("内务卫生");
        rule.setItemName("被子叠放不合格");
        rule.setPoints(2);
        rule.setIsActive(true);
    }

    @Test
    void shouldCreateRuleSuccessfully() {
        // Given
        when(ruleRepository.save(any(DeductionRule.class))).thenReturn(rule);

        // When
        DeductionRule result = ruleService.createRule(createRequest);

        // Then
        assertNotNull(result);
        assertEquals("内务卫生", result.getCategory());
        assertEquals("被子叠放不合格", result.getItemName());
        assertEquals(2, result.getPoints());
        assertTrue(result.getIsActive());
        verify(ruleRepository, times(1)).save(any(DeductionRule.class));
    }

    @Test
    void shouldUpdateRuleSuccessfully() {
        // Given
        when(ruleRepository.findById(1)).thenReturn(Optional.of(rule));
        when(ruleRepository.save(any(DeductionRule.class))).thenReturn(rule);

        // When
        DeductionRule result = ruleService.updateRule(1, updateRequest);

        // Then
        assertNotNull(result);
        verify(ruleRepository, times(1)).save(any(DeductionRule.class));
    }

    @Test
    void shouldThrowExceptionWhenRuleNotFound() {
        // Given
        when(ruleRepository.findById(1)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(BusinessException.class, () -> {
            ruleService.updateRule(1, updateRequest);
        });
    }

    @Test
    void shouldToggleRuleStatusSuccessfully() {
        // Given
        when(ruleRepository.findById(1)).thenReturn(Optional.of(rule));
        when(ruleRepository.save(any(DeductionRule.class))).thenReturn(rule);

        // When
        ruleService.toggleRuleStatus(1, false);

        // Then
        verify(ruleRepository, times(1)).save(any(DeductionRule.class));
    }
}
