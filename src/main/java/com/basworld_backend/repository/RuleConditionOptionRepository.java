package com.basworld_backend.repository;

import com.basworld_backend.entity.RuleConditionOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RuleConditionOptionRepository extends JpaRepository<RuleConditionOption, Long> {
    List<RuleConditionOption> findByRuleConditionId(Long ruleConditionId);
}