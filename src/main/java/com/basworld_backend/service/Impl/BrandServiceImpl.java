package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.BrandDTO;
import com.basworld_backend.entity.Brand;
import com.basworld_backend.mapper.BrandMapper;
import com.basworld_backend.repository.BrandRepository;
import com.basworld_backend.service.BrandService;
import com.basworld_backend.service.WebSocketEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;
    private final WebSocketEventPublisher webSocketEventPublisher;

    public BrandServiceImpl(BrandRepository brandRepository, BrandMapper brandMapper, WebSocketEventPublisher webSocketEventPublisher) {
        this.brandRepository = brandRepository;
        this.brandMapper = brandMapper;
        this.webSocketEventPublisher = webSocketEventPublisher;
    }

    @Override
    public BrandDTO createBrand(BrandDTO brandDTO) {
        if (brandRepository.findByName(brandDTO.getName()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Brand with name '" + brandDTO.getName() + "' already exists"
            );
        }

        Brand brand = new Brand();
        brand.setName(brandDTO.getName());
        brand.setDescription(brandDTO.getDescription());
        brand.setActive(brandDTO.getActive() != null ? brandDTO.getActive() : true);

        Brand savedBrand = brandRepository.save(brand);
        webSocketEventPublisher.publishUpdateEvent("BRAND", brandMapper.toDTO(savedBrand));
        return brandMapper.toDTO(savedBrand);
    }

    @Override
    public BrandDTO getBrandById(Long id) {
        Brand brand = verifyBrandExists(id);
        return brandMapper.toDTO(brand);
    }

    @Override
    public List<BrandDTO> getAllBrands() {
        return brandRepository.findAll().stream()
                .map(brandMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BrandDTO> getActiveBrands() {
        return brandRepository.findByActiveTrue().stream()
                .map(brandMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BrandDTO updateBrand(Long id, BrandDTO brandDTO) {
        Brand brand = verifyBrandExists(id);

        if (!brand.getName().equals(brandDTO.getName()) &&
                brandRepository.findByName(brandDTO.getName()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Brand with name '" + brandDTO.getName() + "' already exists"
            );
        }

        brand.setName(brandDTO.getName());
        brand.setDescription(brandDTO.getDescription());
        brand.setActive(brandDTO.getActive() != null ? brandDTO.getActive() : brand.getActive());

        Brand updatedBrand = brandRepository.save(brand);
        webSocketEventPublisher.publishUpdateEvent("BRAND", brandMapper.toDTO(updatedBrand));
        return brandMapper.toDTO(updatedBrand);
    }

    @Override
    public void deleteBrand(Long id) {
        Brand brand = verifyBrandExists(id);
        brandRepository.delete(brand);
        webSocketEventPublisher.publishDeleteEvent("BRAND", id);
    }

    private Brand verifyBrandExists(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Brand not found with ID: " + id
                ));
    }
}