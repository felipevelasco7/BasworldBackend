package com.basworld_backend.mapper;

import com.basworld_backend.dto.SubcategoryDTO;
import com.basworld_backend.entity.Subcategory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SubcategoryMapper {

    public SubcategoryDTO toSubcategoryDTO(Subcategory subcategory) {
        if (subcategory == null) {
            return null;
        }

        SubcategoryDTO dto = new SubcategoryDTO();
        dto.setId(subcategory.getId());
        dto.setName(subcategory.getName());
        dto.setCategoryId(subcategory.getCategory().getId());
        dto.setCategoryName(subcategory.getCategory().getName());
        dto.setIsActive(subcategory.getIsActive());
        return dto;
    }

    public Subcategory toSubcategory(SubcategoryDTO dto) {
        if (dto == null) {
            return null;
        }

        Subcategory subcategory = new Subcategory();
        subcategory.setId(dto.getId());
        subcategory.setName(dto.getName());
        subcategory.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);

        return subcategory;
    }

    public List<SubcategoryDTO> toSubcategoryDTOList(List<Subcategory> subcategories) {
        return subcategories.stream()
                .map(this::toSubcategoryDTO)
                .collect(Collectors.toList());
    }
}