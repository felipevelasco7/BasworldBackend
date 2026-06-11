package com.basworld_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rule_conditions")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class RuleCondition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "display_name", nullable = false, unique = true)
    private String displayName;

    @OneToMany(mappedBy = "ruleCondition", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RuleConditionOption> options = new ArrayList<>();
}