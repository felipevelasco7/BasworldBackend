package com.basworld_backend.service;

import com.basworld_backend.dto.ProductAvailabilityDTO;
import com.basworld_backend.dto.ProductDTO;
import com.basworld_backend.dto.ProductFilterDTO;
import com.basworld_backend.dto.ProductFilterOptionsDTO;
import com.basworld_backend.entity.Depot;
import com.basworld_backend.entity.Product;
import com.basworld_backend.entity.ProductDepot;
import com.basworld_backend.entity.enums.OfferingMode;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductTypeName;
import com.basworld_backend.mapper.ProductMapper;
import com.basworld_backend.repository.DepotRepository;
import com.basworld_backend.repository.ProductDepotRepository;
import com.basworld_backend.repository.ProductRepository;
import com.basworld_backend.repository.ProductTypeRepository;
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
    private final ProductDepotRepository productDepotRepository;
    private final ProductTypeRepository productTypeRepository;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper, DepotRepository depotRepository, ProductDepotRepository productDepotRepository, ProductTypeRepository productTypeRepository) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.depotRepository = depotRepository;
        this.productDepotRepository = productDepotRepository;
        this.productTypeRepository = productTypeRepository;
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setStatus(productDTO.getStatus() != null ? productDTO.getStatus() : ProductStatus.DRAFT);
        // TODO: resolve category, subcategory entities (service layer sprint)
        if (productDTO.getProductType() != null) {
            productTypeRepository.findByName(productDTO.getProductType())
                    .ifPresent(product::setProductType);
        }
        return productMapper.toProductDTO(productRepository.save(product));
    }

    @Override
    public List<ProductDTO> getFilteredProducts(ProductFilterDTO filter) {
        List<Product> productList = productRepository.findAll();

        if (filter.getCategoryId() != null) {
            productList.removeIf(p -> p.getCategory() == null || !p.getCategory().getId().equals(filter.getCategoryId()));
        }
        if (filter.getProductTypeId() != null) {
            productList.removeIf(p -> p.getProductType() == null || !p.getProductType().getId().equals(filter.getProductTypeId()));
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

        dto.setProductTypes(List.of(ProductTypeName.values()));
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
    public List<ProductAvailabilityDTO> getFilteredAvailabilityProducts(ProductFilterDTO filter) {
        List<ProductDepot> productDepots = productDepotRepository.findAll();

        if (filter.getName() != null) {
            productDepots.removeIf(productDepot -> productDepot.getProduct() == null || productDepot.getProduct().getName() == null ||
                            !productDepot.getProduct().getName()
                                    .toLowerCase()
                                    .contains(filter.getName().toLowerCase())
            );
        }

        if (filter.getDepotName() != null) {
            productDepots.removeIf(productDepot ->
                    productDepot.getDepot() == null ||
                            productDepot.getDepot().getName() == null ||
                            !productDepot.getDepot().getName().equals(filter.getDepotName())
            );
        }

        if (filter.getAvailable() != null) {
            productDepots.removeIf(productDepot ->
                    productDepot.isAvailable() != filter.getAvailable()
            );
        }

        if (filter.getOfferingMode() != null) {
            productDepots.removeIf(productDepot ->
                    productDepot.getOfferingMode() == null ||
                            !productDepot.getOfferingMode().equals(filter.getOfferingMode())
            );
        }

        List<ProductAvailabilityDTO> result = new ArrayList<>();

        for (ProductDepot productDepot : productDepots) {
            ProductAvailabilityDTO dto = getAvailabilityDTO(productDepot);

            result.add(dto);
        }

        return result;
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
        // TODO: resolve category, subcategory entities (service layer sprint)
        if (productDTO.getProductType() != null) {
            productTypeRepository.findByName(productDTO.getProductType())
                    .ifPresent(product::setProductType);
        }
        return productMapper.toProductDTO(productRepository.save(product));
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return productMapper.toProductDTO(product);
    }

    private static ProductAvailabilityDTO getAvailabilityDTO(ProductDepot productDepot) {
        ProductAvailabilityDTO dto = new ProductAvailabilityDTO();

        dto.setProductId(productDepot.getProduct().getId());
        dto.setProductName(productDepot.getProduct().getName());
        dto.setProductStatus(productDepot.getProduct().getStatus().name());

        dto.setDepotId(productDepot.getDepot().getId());
        dto.setDepotName(productDepot.getDepot().getName());
        dto.setDepotLocation(productDepot.getDepot().getLocation());

        dto.setStockQuantity(productDepot.getStockQuantity());
        dto.setAvailable(productDepot.isAvailable());
        dto.setOfferingMode(productDepot.getOfferingMode().name());
        return dto;
    }
}
