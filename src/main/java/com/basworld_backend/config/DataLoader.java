package com.basworld_backend.config;

import com.basworld_backend.entity.*;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductTypeName;
import com.basworld_backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final CountryRepository countryRepository;
    private final CategoryRepository categoryRepository;
    private final DepotRepository depotRepository;
    private final ProductRepository productRepository;

    public DataLoader(
            CountryRepository countryRepository,
            CategoryRepository categoryRepository,
            DepotRepository depotRepository,
            ProductRepository productRepository
    ) {
        this.countryRepository = countryRepository;
        this.categoryRepository = categoryRepository;
        this.depotRepository = depotRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        seedCountries();
        seedCategories();
        seedDepots();
        seedProducts();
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

        String[] physicalCats = {"Tyres", "Rims", "Batteries"};
        String[] serviceCats  = {"Maintenance", "Inspection"};
        String[] documentCats = {"Insurance", "Warranty"};

        for (String name : physicalCats) saveCategory(name, ProductTypeName.PHYSICAL);
        for (String name : serviceCats)  saveCategory(name, ProductTypeName.SERVICE);
        for (String name : documentCats) saveCategory(name, ProductTypeName.DOCUMENT);
    }

    private void saveCategory(String name, ProductTypeName productType) {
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

        Category tyres       = categoryRepository.findByProductType(ProductTypeName.PHYSICAL).get(0);
        Category maintenance = categoryRepository.findByProductType(ProductTypeName.SERVICE).get(0);
        Category insurance   = categoryRepository.findByProductType(ProductTypeName.DOCUMENT).get(0);

        Object[][] products = {
                {"Winter Tyre Set 22.5\"",  "Heavy-duty winter tyres for trucks.",  ProductStatus.ACTIVE, ProductTypeName.PHYSICAL, tyres},
                {"Summer Tyre Set 22.5\"",  "Standard summer tyres for trucks.",    ProductStatus.ACTIVE, ProductTypeName.PHYSICAL, tyres},
                {"Annual Maintenance",      "Full vehicle maintenance package.",     ProductStatus.ACTIVE, ProductTypeName.SERVICE,  maintenance},
                {"Road Inspection",         "Roadworthiness inspection service.",    ProductStatus.DRAFT,  ProductTypeName.SERVICE,  maintenance},
                {"Fleet Insurance Policy",  "Comprehensive fleet insurance.",        ProductStatus.ACTIVE, ProductTypeName.DOCUMENT, insurance},
        };

        for (Object[] p : products) {
            Product product = new Product();
            product.setName((String) p[0]);
            product.setDescription((String) p[1]);
            product.setStatus((ProductStatus) p[2]);
            product.setProductType((ProductTypeName) p[3]);
            product.setCategory((Category) p[4]);
            productRepository.save(product);
        }
    }
}