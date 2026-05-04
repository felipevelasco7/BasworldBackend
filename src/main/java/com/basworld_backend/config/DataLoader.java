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
    private final SubcategoryRepository subcategoryRepository;
    private final DepotRepository depotRepository;
    private final ProductRepository productRepository;

    public DataLoader(
            CountryRepository countryRepository,
            CategoryRepository categoryRepository,
            SubcategoryRepository subcategoryRepository,
            DepotRepository depotRepository,
            ProductRepository productRepository
    ) {
        this.countryRepository = countryRepository;
        this.categoryRepository = categoryRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.depotRepository = depotRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        seedCountries();
        seedCategories();
        seedSubcategories();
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

        String[][] physicalCats = {{"Tyres"}, {"Rims"}, {"Batteries"}};
        String[][] serviceCats  = {{"Maintenance"}, {"Inspection"}};
        String[][] documentCats = {{"Insurance"}, {"Warranty"}};

        for (String[] c : physicalCats) saveCategory(c[0], ProductTypeName.PHYSICAL);
        for (String[] c : serviceCats)  saveCategory(c[0], ProductTypeName.SERVICE);
        for (String[] c : documentCats) saveCategory(c[0], ProductTypeName.DOCUMENT);
    }

    private void saveCategory(String name, ProductTypeName productTypeName) {
        Category category = new Category();
        category.setName(name);
        category.setIsActive(true);
        category.setProductType(productTypeName);
        categoryRepository.save(category);
    }

    private void seedSubcategories() {
        if (subcategoryRepository.count() > 0) return;

        Category tyres = categoryRepository.findByNameAndProductType("Tyres", ProductTypeName.PHYSICAL)
                .orElseThrow(() -> new RuntimeException("Tyres category not found"));
        Category maintenance = categoryRepository.findByNameAndProductType("Maintenance", ProductTypeName.SERVICE)
                .orElseThrow(() -> new RuntimeException("Maintenance category not found"));
        Category insurance = categoryRepository.findByNameAndProductType("Insurance", ProductTypeName.DOCUMENT)
                .orElseThrow(() -> new RuntimeException("Insurance category not found"));

        String[][] tyresSubs = {{"Summer Tyres"}, {"Winter Tyres"}, {"All-Season Tyres"}};
        String[][] maintenanceSubs = {{"Oil Change"}, {"Filter Replacement"}, {"Brake Service"}};
        String[][] insuranceSubs = {{"Third Party"}, {"Comprehensive"}};

        for (String[] s : tyresSubs) saveSubcategory(s[0], tyres);
        for (String[] s : maintenanceSubs) saveSubcategory(s[0], maintenance);
        for (String[] s : insuranceSubs) saveSubcategory(s[0], insurance);
    }

    private void saveSubcategory(String name, Category category) {
        Subcategory subcategory = new Subcategory();
        subcategory.setName(name);
        subcategory.setIsActive(true);
        subcategory.setCategory(category);
        subcategoryRepository.save(subcategory);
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

        Category tyres = categoryRepository.findByNameAndProductType("Tyres", ProductTypeName.PHYSICAL)
                .orElseThrow(() -> new RuntimeException("Tyres category not found"));
        Category maintenance = categoryRepository.findByNameAndProductType("Maintenance", ProductTypeName.SERVICE)
                .orElseThrow(() -> new RuntimeException("Maintenance category not found"));
        Category insurance = categoryRepository.findByNameAndProductType("Insurance", ProductTypeName.DOCUMENT)
                .orElseThrow(() -> new RuntimeException("Insurance category not found"));

        Subcategory winterTyres = subcategoryRepository.findByNameAndCategoryId("Winter Tyres", tyres.getId())
                .orElseThrow(() -> new RuntimeException("Winter Tyres subcategory not found"));
        Subcategory summerTyres = subcategoryRepository.findByNameAndCategoryId("Summer Tyres", tyres.getId())
                .orElseThrow(() -> new RuntimeException("Summer Tyres subcategory not found"));
        Subcategory oilChange = subcategoryRepository.findByNameAndCategoryId("Oil Change", maintenance.getId())
                .orElseThrow(() -> new RuntimeException("Oil Change subcategory not found"));
        Subcategory thirdParty = subcategoryRepository.findByNameAndCategoryId("Third Party", insurance.getId())
                .orElseThrow(() -> new RuntimeException("Third Party subcategory not found"));

        Object[][] products = {
                {"Winter Tyre Set 22.5\"",  "Heavy-duty winter tyres for trucks.",  ProductStatus.ACTIVE, winterTyres, tyres},
                {"Summer Tyre Set 22.5\"",  "Standard summer tyres for trucks.",    ProductStatus.ACTIVE, summerTyres, tyres},
                {"Annual Maintenance",      "Full vehicle maintenance package.",     ProductStatus.ACTIVE, oilChange, maintenance},
                {"Road Inspection",         "Roadworthiness inspection service.",    ProductStatus.DRAFT,  oilChange, maintenance},
                {"Fleet Insurance Policy",  "Comprehensive fleet insurance.",        ProductStatus.ACTIVE, thirdParty, insurance},
        };

        for (Object[] p : products) {
            Product product = new Product();
            product.setName((String) p[0]);
            product.setDescription((String) p[1]);
            product.setStatus((ProductStatus) p[2]);
            product.setSubcategory((Subcategory) p[3]);
            product.setCategory((Category) p[4]);
            productRepository.save(product);
        }
    }
}