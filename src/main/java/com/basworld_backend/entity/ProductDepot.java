package com.basworld_backend.entity;

import com.basworld_backend.entity.enums.OfferingMode;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product_depots")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ProductDepot {

    @EmbeddedId
    private ProductDepotId id;

    @MapsId("productId")
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @MapsId("depotId")
    @ManyToOne
    @JoinColumn(name = "depot_id")
    private Depot depot;

    @Column(name = "is_available")
    private Boolean available;

    @Column (name = "stock_quantity")
    private Long stockQuantity;

    @Enumerated(EnumType.STRING)
    private OfferingMode offeringMode;

    @Column
    private BigDecimal cost;

    @Column
    private BigDecimal price;

    @OneToMany(mappedBy = "productDepot", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<ProductRule> eligibilityRules = new ArrayList<>();
}
