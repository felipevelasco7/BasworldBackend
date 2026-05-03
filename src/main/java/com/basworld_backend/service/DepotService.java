package com.basworld_backend.service;

import com.basworld_backend.dto.DepotDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface DepotService {
    DepotDTO createDepot(DepotDTO depotDTO);
    List<DepotDTO> getAllDepots();
    DepotDTO getDepotById(Long id);
    DepotDTO updateDepot(Long id, DepotDTO depotDTO);
    void deleteDepot(Long id);
}