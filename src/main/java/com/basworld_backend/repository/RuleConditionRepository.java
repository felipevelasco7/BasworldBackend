package com.basworld_backend.repository;

import com.basworld_backend.entity.RuleCondition;
import com.basworld_backend.entity.enums.ConditionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RuleConditionRepository extends JpaRepository<RuleCondition, Long> {
    List<RuleCondition> findByRuleId(Long ruleId);

    List<RuleCondition> findByRuleIdAndConditionType(Long ruleId, ConditionType conditionType);

}
