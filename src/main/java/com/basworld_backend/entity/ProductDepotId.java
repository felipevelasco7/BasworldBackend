package com.basworld_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

//this represents the composite key. in intellij this is the way it makes it composite in mysql
@Embeddable
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode
public class ProductDepotId implements Serializable {

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "depot_id")
    private Long depotId;
}
