package com.harmonydorm.service.impl;

import com.harmonydorm.dto.CreateRuleRequest;
import com.harmonydorm.dto.UpdateRuleRequest;
import com.harmonydorm.entity.DeductionRule;
import com.harmonydorm.exception.BusinessException;
import com.harmonydorm.exception.ErrorCode;
import com.harmonydorm.repository.DeductionRecordRepository;
import com.harmonydorm.repository.DeductionRuleRepository;
import com.harmonydorm.service.DeductionRuleService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeductionRuleServiceImpl implements DeductionRuleService {

    private final DeductionRuleRepository ruleRepository;
    private final DeductionRecordRepository recordRepository;

    public DeductionRuleServiceImpl(DeductionRuleRepository ruleRepository, DeductionRecordRepository recordRepository) {
        this.ruleRepository = ruleRepository;
        this.recordRepository = recordRepository;
    }

    @Override
    @Transactional
    public DeductionRule createRule(CreateRuleRequest request) {
        DeductionRule rule = new DeductionRule();
        rule.setCategory(request.getCategory());
        rule.setItemName(request.getItemName());
        rule.setPoints(request.getPoints());
        rule.setDescription(request.getDescription());
        rule.setIsActive(true);
        return ruleRepository.save(rule);
    }

    @Override
    @Transactional
    public DeductionRule updateRule(Integer ruleId, UpdateRuleRequest request) {
        DeductionRule rule = getRuleById(ruleId);

        if (request.getCategory() != null) {
            rule.setCategory(request.getCategory());
        }
        if (request.getItemName() != null) {
            rule.setItemName(request.getItemName());
        }
        if (request.getPoints() != null) {
            rule.setPoints(request.getPoints());
        }
        if (request.getDescription() != null) {
            rule.setDescription(request.getDescription());
        }

        return ruleRepository.save(rule);
    }

    @Override
    @Transactional
    public void deleteRule(Integer ruleId) {
        DeductionRule rule = getRuleById(ruleId);

        // 检查是否有关联的扣分记录
        // 注意：这里使用简单的检查，实际使用时需要根据 recordRepository 的方法调整
        // 由于 DeductionRecordRepository 可能没有 countByRuleId 方法，我们使用其他方式检查
        boolean hasRecords = recordRepository.findAll().stream()
                .anyMatch(record -> record.getRuleId().equals(ruleId));

        if (hasRecords) {
            throw new BusinessException(ErrorCode.RULE_IS_ACTIVE);
        }

        ruleRepository.delete(rule);
    }

    @Override
    public DeductionRule getRuleById(Integer ruleId) {
        return ruleRepository.findById(ruleId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RULE_NOT_FOUND));
    }

    @Override
    public List<DeductionRule> getAllRules() {
        return ruleRepository.findAll();
    }

    @Override
    public List<DeductionRule> getRulesByCategory(String category) {
        return ruleRepository.findByCategory(category);
    }

    @Override
    public List<DeductionRule> getActiveRules() {
        return ruleRepository.findByIsActiveTrue();
    }

    @Override
    @Transactional
    public void toggleRuleStatus(Integer ruleId, Boolean isActive) {
        DeductionRule rule = getRuleById(ruleId);
        rule.setIsActive(isActive);
        ruleRepository.save(rule);
    }
}
