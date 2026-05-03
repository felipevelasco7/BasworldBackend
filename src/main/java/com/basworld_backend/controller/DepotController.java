package com.basworld_backend.controller;

import com.basworld_backend.dto.DepotDTO;
import com.basworld_backend.service.DepotService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/depots")
public class DepotController {
    private final DepotService service;

    public DepotController(DepotService service) {
        this.service = service;
    }

    @PostMapping("/create")
    public ResponseEntity<DepotDTO> createDepot(@Valid @RequestBody DepotDTO dto) {
        return ResponseEntity.ok(service.createDepot(dto));
    }

    @GetMapping
    public ResponseEntity<List<DepotDTO>> getAllDepots() {
        return ResponseEntity.ok(service.getAllDepots());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepotDTO> getDepotById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getDepotById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepotDTO> updateDepot(@PathVariable Long id, @Valid @RequestBody DepotDTO dto) {
        return ResponseEntity.ok(service.updateDepot(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepot(@PathVariable Long id) {
        service.deleteDepot(id);
        return ResponseEntity.noContent().build();
    }
}