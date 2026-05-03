package com.basworld_backend.controller;

import com.basworld_backend.dto.DepotDTO;
import com.basworld_backend.service.DepotService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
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
        DepotDTO created = service.create(dto);
        return ResponseEntity.created(URI.create("/depots/" + created.getId())).body(created);
    }

    @GetMapping
    public ResponseEntity<List<DepotDTO>> getAllDepots() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepotDTO> getDepotById(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepotDTO> updateDepot(@PathVariable Long id, @Valid @RequestBody DepotDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepot(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}