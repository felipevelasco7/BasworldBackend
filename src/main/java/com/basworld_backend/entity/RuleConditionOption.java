package com.basworld_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rule_condition_options")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class RuleConditionOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "rule_condition_id", nullable = false)
    private RuleCondition ruleCondition;

    @Column(name = "option_value", nullable = false)
    private String value;

    @Column(name = "display_name", nullable = false)
    private String displayName;
}