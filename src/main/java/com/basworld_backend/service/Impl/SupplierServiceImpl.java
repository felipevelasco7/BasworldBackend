package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.SupplierDTO;
import com.basworld_backend.entity.Supplier;
import com.basworld_backend.mapper.SupplierMapper;
import com.basworld_backend.repository.SupplierRepository;
import com.basworld_backend.service.SupplierService;
import com.basworld_backend.service.WebSocketEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
    private final WebSocketEventPublisher webSocketEventPublisher;

    public SupplierServiceImpl(SupplierRepository supplierRepository, SupplierMapper supplierMapper, WebSocketEventPublisher webSocketEventPublisher) {
        this.supplierRepository = supplierRepository;
        this.supplierMapper = supplierMapper;
        this.webSocketEventPublisher = webSocketEventPublisher;
    }

    @Override
    public SupplierDTO createSupplier(SupplierDTO supplierDTO) {
        if (supplierRepository.findByName(supplierDTO.getName()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Supplier with name '" + supplierDTO.getName() + "' already exists"
            );
        }

        Supplier supplier = new Supplier();
        supplier.setName(supplierDTO.getName());
        supplier.setDescription(supplierDTO.getDescription());
        supplier.setActive(supplierDTO.getActive() != null ? supplierDTO.getActive() : true);

        Supplier savedSupplier = supplierRepository.save(supplier);
        webSocketEventPublisher.publishUpdateEvent("SUPPLIER", supplierMapper.toDTO(savedSupplier));
        return supplierMapper.toDTO(savedSupplier);
    }

    @Override
    public SupplierDTO getSupplierById(Long id) {
        Supplier supplier = verifySupplierExists(id);
        return supplierMapper.toDTO(supplier);
    }

    @Override
    public List<SupplierDTO> getAllSuppliers() {
        return supplierRepository.findAll().stream()
                .map(supplierMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SupplierDTO> getActiveSuppliers() {
        return supplierRepository.findByActiveTrue().stream()
                .map(supplierMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SupplierDTO updateSupplier(Long id, SupplierDTO supplierDTO) {
        Supplier supplier = verifySupplierExists(id);

        if (!supplier.getName().equals(supplierDTO.getName()) &&
                supplierRepository.findByName(supplierDTO.getName()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Supplier with name '" + supplierDTO.getName() + "' already exists"
            );
        }

        supplier.setName(supplierDTO.getName());
        supplier.setDescription(supplierDTO.getDescription());
        supplier.setActive(supplierDTO.getActive() != null ? supplierDTO.getActive() : supplier.getActive());

        Supplier updatedSupplier = supplierRepository.save(supplier);
        webSocketEventPublisher.publishUpdateEvent("SUPPLIER", supplierMapper.toDTO(updatedSupplier));
        return supplierMapper.toDTO(updatedSupplier);
    }

    @Override
    public void deleteSupplier(Long id) {
        Supplier supplier = verifySupplierExists(id);
        supplierRepository.delete(supplier);
        webSocketEventPublisher.publishDeleteEvent("SUPPLIER", id);
    }

    private Supplier verifySupplierExists(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Supplier not found with ID: " + id
                ));
    }
}