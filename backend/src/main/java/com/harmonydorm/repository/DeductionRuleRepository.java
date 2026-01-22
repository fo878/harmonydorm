package com.harmonydorm.repository;

import com.harmonydorm.entity.DeductionRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeductionRuleRepository extends JpaRepository<DeductionRule, Integer> {

    List<DeductionRule> findByCategory(String category);

    List<DeductionRule> findByIsActiveTrue();

    List<DeductionRule> findByCategoryAndIsActiveTrue(String category);

    boolean existsByRuleId(Integer ruleId);
}
