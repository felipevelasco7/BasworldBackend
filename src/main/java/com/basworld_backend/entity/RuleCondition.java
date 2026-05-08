package com.basworld_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rule_conditions")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class RuleCondition {
    //TODO: Hardcode this area to resemble the current format

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "rule_id", nullable = false)
    private ProductRule rule;

    private String attribute;

    private String operator;

    @Column(name = "condition_value")
    private String value;
}
