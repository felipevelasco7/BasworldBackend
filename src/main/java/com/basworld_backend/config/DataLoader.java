package com.basworld_backend.config;

import com.basworld_backend.entity.*;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductTypeName;
import com.basworld_backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataLoader implements CommandLineRunner {

    private final ProductTypeRepository productTypeRepository;
    private final CountryRepository countryRepository;
    private final CategoryRepository categoryRepository;
    private final DepotRepository depotRepository;
    private final ProductRepository productRepository;

    public DataLoader(
            ProductTypeRepository productTypeRepository,
            CountryRepository countryRepository,
            CategoryRepository categoryRepository,
            DepotRepository depotRepository,
            ProductRepository productRepository
    ) {
        this.productTypeRepository = productTypeRepository;
        this.countryRepository = countryRepository;
        this.categoryRepository = categoryRepository;
        this.depotRepository = depotRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        seedProductTypes();
        seedCountries();
        seedCategories();
        seedDepots();
        seedProducts();
    }

    private void seedProductTypes() {
        Arrays.stream(ProductTypeName.values()).forEach(name -> {
            if (productTypeRepository.findByName(name).isEmpty()) {
                ProductType pt = new ProductType();
                pt.setName(name);
                productTypeRepository.save(pt);
            }
        });
    }

    private void seedCountries() {
        if (countryRepository.count() > 0) return;

        String[][] countries = {
                {"Netherlands", "NL", "EUR"},
                {"Germany",     "DE", "EUR"},
                {"France",      "FR", "EUR"},
                {"Belgium",     "BE", "EUR"},
                {"Poland",      "PL", "PLN"},
        };

        for (String[] c : countries) {
            Country country = new Country();
            country.setName(c[0]);
            country.setCode(c[1]);
            country.setCurrency(c[2]);
            countryRepository.save(country);
        }
    }

    private void seedCategories() {
        if (categoryRepository.count() > 0) return;

        ProductType physical = productTypeRepository.findByName(ProductTypeName.PHYSICAL).orElseThrow();
        ProductType service  = productTypeRepository.findByName(ProductTypeName.SERVICE).orElseThrow();
        ProductType document = productTypeRepository.findByName(ProductTypeName.DOCUMENT).orElseThrow();

        String[][] physicalCats = {{"Tyres", "true"}, {"Rims", "true"}, {"Batteries", "true"}};
        String[][] serviceCats  = {{"Maintenance", "true"}, {"Inspection", "true"}};
        String[][] documentCats = {{"Insurance", "true"}, {"Warranty", "true"}};

        for (String[] c : physicalCats) saveCategory(c[0], physical);
        for (String[] c : serviceCats)  saveCategory(c[0], service);
        for (String[] c : documentCats) saveCategory(c[0], document);
    }

    private void saveCategory(String name, ProductType productType) {
        Category category = new Category();
        category.setName(name);
        category.setActive(true);
        category.setProductType(productType);
        categoryRepository.save(category);
    }

    private void seedDepots() {
        if (depotRepository.count() > 0) return;

        Country nl = countryRepository.findByCode("NL").orElseThrow();
        Country de = countryRepository.findByCode("DE").orElseThrow();
        Country fr = countryRepository.findByCode("FR").orElseThrow();
        Country be = countryRepository.findByCode("BE").orElseThrow();
        Country pl = countryRepository.findByCode("PL").orElseThrow();

        Object[][] depots = {
                {"Amsterdam Central", "Amsterdam",  nl},
                {"Rotterdam Port",    "Rotterdam",  nl},
                {"Berlin West",       "Berlin",     de},
                {"Munich South",      "Munich",     de},
                {"Paris Nord",        "Paris",      fr},
                {"Brussels South",    "Brussels",   be},
                {"Warsaw East",       "Warsaw",     pl},
        };

        for (Object[] d : depots) {
            Depot depot = new Depot();
            depot.setName((String) d[0]);
            depot.setLocation((String) d[1]);
            depot.setCountry((Country) d[2]);
            depotRepository.save(depot);
        }
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        ProductType physical = productTypeRepository.findByName(ProductTypeName.PHYSICAL).orElseThrow();
        ProductType service  = productTypeRepository.findByName(ProductTypeName.SERVICE).orElseThrow();
        ProductType document = productTypeRepository.findByName(ProductTypeName.DOCUMENT).orElseThrow();

        Category tyres       = categoryRepository.findByProductTypeId(physical.getId()).get(0);
        Category maintenance = categoryRepository.findByProductTypeId(service.getId()).get(0);
        Category insurance   = categoryRepository.findByProductTypeId(document.getId()).get(0);

        Object[][] products = {
                {"Winter Tyre Set 22.5\"",  "Heavy-duty winter tyres for trucks.",  ProductStatus.ACTIVE, physical, tyres},
                {"Summer Tyre Set 22.5\"",  "Standard summer tyres for trucks.",    ProductStatus.ACTIVE, physical, tyres},
                {"Annual Maintenance",      "Full vehicle maintenance package.",     ProductStatus.ACTIVE, service,  maintenance},
                {"Road Inspection",         "Roadworthiness inspection service.",    ProductStatus.DRAFT,  service,  maintenance},
                {"Fleet Insurance Policy",  "Comprehensive fleet insurance.",        ProductStatus.ACTIVE, document, insurance},
        };

        for (Object[] p : products) {
            Product product = new Product();
            product.setName((String) p[0]);
            product.setDescription((String) p[1]);
            product.setStatus((ProductStatus) p[2]);
            product.setProductType((ProductType) p[3]);
            product.setCategory((Category) p[4]);
            productRepository.save(product);
        }
    }
}