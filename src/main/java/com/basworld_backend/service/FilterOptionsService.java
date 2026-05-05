package com.basworld_backend.service;

import com.basworld_backend.dto.ProductFilterOptionsDTO;
import org.springframework.stereotype.Service;

@Service
public interface FilterOptionsService {
    ProductFilterOptionsDTO getFilterOptions();
}
