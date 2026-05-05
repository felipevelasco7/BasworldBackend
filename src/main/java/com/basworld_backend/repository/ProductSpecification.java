package com.basworld_backend.repository;

import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.entity.Product;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> filter(ProductFilterDTO filterDTO) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filterDTO.getName() != null && !filterDTO.getName().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + filterDTO.getName().toLowerCase() + "%"
                ));
            }

            if (filterDTO.getCategoryName() != null && !filterDTO.getCategoryName().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("category").get("name")),
                        "%" + filterDTO.getCategoryName().toLowerCase() + "%"
                ));
            }

            if (filterDTO.getSubcategoryName() != null && !filterDTO.getSubcategoryName().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("subcategory").get("name")),
                        "%" + filterDTO.getSubcategoryName().toLowerCase() + "%"
                ));
            }

            if (filterDTO.getProductTypeId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("productType"), filterDTO.getProductTypeId()));
            }

            if (filterDTO.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), filterDTO.getStatus()));
            }

            if (filterDTO.getCategoryId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), filterDTO.getCategoryId()));
            }

            if (filterDTO.getSubcategoryId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("subcategory").get("id"), filterDTO.getSubcategoryId()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }}