package com.basworld_backend.entity;

import com.basworld_backend.entity.enums.LogicalOperator;
import com.basworld_backend.entity.enums.OfferingMode;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "eligibility_rules")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ProductRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "product_id", nullable = false),
            @JoinColumn(name = "depot_id", nullable = false)
    })
    private ProductDepot productDepot;

    // Governs how condition GROUPS are combined (e.g. Brand-group AND VehicleType-group).
    // Within a single group, selected options are always OR'd (hardcoded — not stored).
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LogicalOperator logicalOperator = LogicalOperator.AND;

    @Column(name = "is_active")
    private Boolean active = true;

    @Column(length = 1000)
    private String description;

    @ManyToMany
    @JoinTable(
            name = "product_rule_selected_options",
            joinColumns = @JoinColumn(name = "rule_id"),
            inverseJoinColumns = @JoinColumn(name = "condition_option_id")
    )
    private List<RuleConditionOption> selectedOptions = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    private OfferingMode offeringMode;
}