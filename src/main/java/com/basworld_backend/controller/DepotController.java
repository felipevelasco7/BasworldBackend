package com.basworld_backend.controller;

import com.basworld_backend.dto.DepotDTO;
import com.basworld_backend.service.DepotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name="Depots")
@RestController
@RequestMapping("/api/depots")
public class DepotController {
    private final DepotService service;

    public DepotController(DepotService service) {
        this.service = service;
    }

    @Operation(summary = "Create depot", description = "Used to create a depot")
    @PostMapping
    public ResponseEntity<DepotDTO> createDepot(@Valid @RequestBody DepotDTO dto) {
        return ResponseEntity.ok(service.createDepot(dto));
    }

    @Operation(summary = "Fetch depots", description = "Used to grab a list of existing depots")
    @GetMapping
    public ResponseEntity<List<DepotDTO>> getAllDepots() {
        return ResponseEntity.ok(service.getAllDepots());
    }

    @Operation(summary = "Fetch a specific depot", description = "Used to grab a specific depot")
    @GetMapping("/{id}")
    public ResponseEntity<DepotDTO> getDepotById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getDepotById(id));
    }

    @Operation(summary = "Edit depot", description = "Used to change a depot")
    @PutMapping("/{id}")
    public ResponseEntity<DepotDTO> updateDepot(@PathVariable Long id, @Valid @RequestBody DepotDTO dto) {
        return ResponseEntity.ok(service.updateDepot(id, dto));
    }

    @Operation(summary = "Delete depot", description = "Used to delete a depot")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepot(@PathVariable Long id) {
        service.deleteDepot(id);
        return ResponseEntity.noContent().build();
    }
}
