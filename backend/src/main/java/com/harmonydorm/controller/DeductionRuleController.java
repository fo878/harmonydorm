package com.harmonydorm.controller;

import com.harmonydorm.dto.ApiResponse;
import com.harmonydorm.dto.CreateRuleRequest;
import com.harmonydorm.dto.RuleStatusRequest;
import com.harmonydorm.dto.UpdateRuleRequest;
import com.harmonydorm.entity.DeductionRule;
import com.harmonydorm.service.DeductionRuleService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rules")
public class DeductionRuleController {

    private final DeductionRuleService ruleService;

    public DeductionRuleController(DeductionRuleService ruleService) {
        this.ruleService = ruleService;
    }

    /**
     * 获取所有规则
     */
    @GetMapping
    public ApiResponse<List<DeductionRule>> getAllRules(
            @RequestParam(required = false) String category) {

        List<DeductionRule> rules;
        if (category != null && !category.isEmpty()) {
            rules = ruleService.getRulesByCategory(category);
        } else {
            rules = ruleService.getAllRules();
        }

        return ApiResponse.success(rules);
    }

    /**
     * 获取启用的规则
     */
    @GetMapping("/active")
    public ApiResponse<List<DeductionRule>> getActiveRules() {
        return ApiResponse.success(ruleService.getActiveRules());
    }

    /**
     * 根据ID获取规则
     */
    @GetMapping("/{ruleId}")
    public ApiResponse<DeductionRule> getRuleById(@PathVariable Integer ruleId) {
        return ApiResponse.success(ruleService.getRuleById(ruleId));
    }

    /**
     * 创建规则（仅管理员）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DeductionRule> createRule(@Valid @RequestBody CreateRuleRequest request) {
        DeductionRule rule = ruleService.createRule(request);
        return ApiResponse.success("规则创建成功", rule);
    }

    /**
     * 更新规则（仅管理员）
     */
    @PutMapping("/{ruleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<DeductionRule> updateRule(
            @PathVariable Integer ruleId,
            @Valid @RequestBody UpdateRuleRequest request) {

        DeductionRule rule = ruleService.updateRule(ruleId, request);
        return ApiResponse.success("规则更新成功", rule);
    }

    /**
     * 删除规则（仅管理员）
     */
    @DeleteMapping("/{ruleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteRule(@PathVariable Integer ruleId) {
        ruleService.deleteRule(ruleId);
        return ApiResponse.success("规则删除成功", null);
    }

    /**
     * 启用/禁用规则（仅管理员）
     */
    @PatchMapping("/{ruleId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> toggleRuleStatus(
            @PathVariable Integer ruleId,
            @Valid @RequestBody RuleStatusRequest request) {

        ruleService.toggleRuleStatus(ruleId, request.getIsActive());
        return ApiResponse.success("规则状态更新成功", null);
    }
}
