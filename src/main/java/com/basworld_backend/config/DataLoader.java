package com.basworld_backend.config;

import com.basworld_backend.entity.ProductType;
import com.basworld_backend.entity.enums.ProductTypeName;
import com.basworld_backend.repository.ProductTypeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataLoader implements CommandLineRunner {

    private final ProductTypeRepository productTypeRepository;

    public DataLoader(ProductTypeRepository productTypeRepository) {
        this.productTypeRepository = productTypeRepository;
    }

    @Override
    public void run(String... args) {
        Arrays.stream(ProductTypeName.values()).forEach(name -> {
            if (productTypeRepository.findByName(name).isEmpty()) {
                ProductType productType = new ProductType();
                productType.setName(name);
                productTypeRepository.save(productType);
            }
        });
    }
}
