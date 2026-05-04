package com.basworld_backend.service.Impl;

import com.basworld_backend.dto.ProductAvailabilityDTO;
import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.Depot;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.ProductDepot;
import com.basworld_backend.entity.enums.OfferingMode;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.mapper.ProductMapper;
import com.basworld_backend.repository.DepotRepository;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final DepotRepository depotRepository;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper, DepotRepository depotRepository, ProductDepotRepository productDepotRepository) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.depotRepository = depotRepository;
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : ProductStatus.DRAFT);
        product.setProductType(productDTO.getProductType());
        return productMapper.toProductDTO(productRepository.save(product));
    }

    @Override
    public List<ProductDTO> getFilteredProducts(ProductFilterDTO filter) {
        List<Product> productList = productRepository.findAll();

        if (filter.getCategoryId() != null) {
            productList.removeIf(p -> p.getCategory() == null || !p.getCategory().getId().equals(filter.getCategoryId()));
        }
        if (filter.getProductType() != null) {
            productList.removeIf(p -> !filter.getProductType().equals(p.getProductType()));
        }
        if (filter.getStatus() != null) {
            productList.removeIf(p -> !filter.getStatus().equals(p.getStatus()));
        }

        List<ProductDTO> result = new ArrayList<>();
        for (Product product : productList) {
            result.add(productMapper.toProductDTO(product));
        }
        return result;
    }

    @Override
    public ProductFilterOptionsDTO getFilterOptions() {
        ProductFilterOptionsDTO dto = new ProductFilterOptionsDTO();

        dto.setProductTypes(List.of(ProductType.values()));
        dto.setStatuses(List.of(ProductStatus.values()));

        List<Depot> depots = depotRepository.findAll();
        List<String> depotNames = new ArrayList<>();

        for (Depot depot : depots) {
            if (depot.getName() != null && !depotNames.contains(depot.getName())) {
                depotNames.add(depot.getName());
            }
        }

        dto.setDepots(depotNames);
        dto.setAvailability(List.of("true", "false"));
        dto.setOfferingModes(List.of(OfferingMode.values()));

        return dto;
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        List<ProductDTO> products = new ArrayList<>();
        for (Product product : productRepository.findAll()) {
            products.add(productMapper.toProductDTO(product));
        }
        return products;
    }

    @Override
    public void deleteProduct(Long id) {
        productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        productRepository.deleteById(id);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : product.getStatus());
        product.setProductType(productDTO.getProductType());
        return productMapper.toProductDTO(productRepository.save(product));
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return productMapper.toProductDTO(product);
    }

}
