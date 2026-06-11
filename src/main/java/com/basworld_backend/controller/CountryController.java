package com.basworld_backend.controller;

import com.basworld_backend.dto.CountryDTO;
import com.basworld_backend.service.CountryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name="Countries")
@RestController
@RequestMapping("/api/countries")
public class CountryController {

    private final CountryService service;

    public CountryController(CountryService service) {
        this.service = service;
    }

    @Operation(summary = "Create country", description = "Used to create a country")
    @PostMapping
    public ResponseEntity<CountryDTO> createCountry(@Valid @RequestBody CountryDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createCountry(dto));
    }

    @Operation(summary = "Fetch countries", description = "Used to grab a list of existing countries")
    @GetMapping
    public ResponseEntity<List<CountryDTO>> getAllCountries() {
        return ResponseEntity.ok(service.getAllCountries());
    }

    @Operation(summary = "Fetch a specific country", description = "Used to grab a specific country")
    @GetMapping("/{id}")
    public ResponseEntity<CountryDTO> getCountryById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getCountryById(id));
    }

    @Operation(summary = "Edit country", description = "Used to change a country")
    @PutMapping("/{id}")
    public ResponseEntity<CountryDTO> updateCountry(@PathVariable Long id, @Valid @RequestBody CountryDTO dto) {
        return ResponseEntity.ok(service.updateCountry(id, dto));
    }

    @Operation(summary = "Delete country", description = "Used to delete a country")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCountry(@PathVariable Long id) {
        service.deleteCountry(id);
        return ResponseEntity.noContent().build();
    }
}
