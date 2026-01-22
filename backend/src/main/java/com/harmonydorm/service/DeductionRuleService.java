package com.harmonydorm.service;

import com.harmonydorm.dto.CreateRuleRequest;
import com.harmonydorm.dto.UpdateRuleRequest;
import com.harmonydorm.entity.DeductionRule;

import java.util.List;

public interface DeductionRuleService {

    DeductionRule createRule(CreateRuleRequest request);

    DeductionRule updateRule(Integer ruleId, UpdateRuleRequest request);

    void deleteRule(Integer ruleId);

    DeductionRule getRuleById(Integer ruleId);

    List<DeductionRule> getAllRules();

    List<DeductionRule> getRulesByCategory(String category);

    List<DeductionRule> getActiveRules();

    void toggleRuleStatus(Integer ruleId, Boolean isActive);
}
