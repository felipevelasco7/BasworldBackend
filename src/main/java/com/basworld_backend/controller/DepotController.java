package com.basworld_backend.controller;

import com.basworld_backend.entity.Depot;
import com.basworld_backend.repository.DepotRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/depots")
public class DepotController {

    private final DepotRepository depotRepository;

    public DepotController(DepotRepository depotRepository) {
        this.depotRepository = depotRepository;
    }

    @GetMapping
    public ResponseEntity<List<Depot>> getAllDepots() {
        return ResponseEntity.ok(depotRepository.findAll());
    }
}
