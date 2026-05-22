package com.basworld_backend.entity;

import com.basworld_backend.entity.enums.LogicalOperator;
import com.basworld_backend.entity.enums.OfferingMode;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product_rules")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ProductRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    private LogicalOperator logicalOperator;

    @Column(name = "is_active")
    private Boolean active;

    @Enumerated(EnumType.STRING)
    private OfferingMode offeringMode;
}
