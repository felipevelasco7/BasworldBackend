package com.basworld_backend.config;

import com.basworld_backend.entity.*;
import com.basworld_backend.entity.enums.OfferingMode;
import com.basworld_backend.entity.enums.ProductStatus;
import com.basworld_backend.entity.enums.ProductType;
import com.basworld_backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final CountryRepository countryRepository;
    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final DepotRepository depotRepository;
    private final ProductRepository productRepository;
    private final ProductDepotRepository productDepotRepository;

    public DataLoader(
            CountryRepository countryRepository,
            CategoryRepository categoryRepository,
            SubcategoryRepository subcategoryRepository,
            DepotRepository depotRepository,
            ProductRepository productRepository,
            ProductDepotRepository productDepotRepository
    ) {
        this.countryRepository = countryRepository;
        this.categoryRepository = categoryRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.depotRepository = depotRepository;
        this.productRepository = productRepository;
        this.productDepotRepository = productDepotRepository;
    }

    @Override
    public void run(String... args) {
        seedCountries();
        seedCategories();
        seedSubcategories();
        seedDepots();
        seedProducts();
        seedProductDepots();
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

        for (String name : physicalCats) saveCategory(name, ProductType.PHYSICAL);
        for (String name : serviceCats)  saveCategory(name, ProductType.SERVICE);
        for (String name : documentCats) saveCategory(name, ProductType.DOCUMENT);
    }

    private void saveCategory(String name, ProductType productType) {
        Category category = new Category();
        category.setName(name);
        category.setActive(true);
        category.setProductType(productType);
        categoryRepository.save(category);
    }

    private void seedSubcategories() {
        if (subcategoryRepository.count() > 0) return;

        // name, category name, active
        Object[][] entries = {
            // Tyres
            {"Truck Tyres",        "Tyres",       true},
            {"Bus Tyres",          "Tyres",       true},
            {"Off-Road Tyres",     "Tyres",       false},
            // Rims
            {"Steel Rims",         "Rims",        true},
            {"Alloy Rims",         "Rims",        true},
            // Batteries
            {"Lead-Acid",          "Batteries",   true},
            {"Lithium-Ion",        "Batteries",   true},
            // Maintenance
            {"Oil & Fluids",       "Maintenance", true},
            {"Brake Service",      "Maintenance", true},
            // Inspection
            {"Annual Check",       "Inspection",  true},
            {"Pre-Trip Check",     "Inspection",  true},
            // Insurance
            {"Third-Party",        "Insurance",   true},
            {"Comprehensive",      "Insurance",   true},
            // Warranty
            {"Powertrain",         "Warranty",    true},
            {"Extended Coverage",  "Warranty",    false},
        };

        for (Object[] e : entries) {
            Category category = categoryRepository.findAll().stream()
                    .filter(c -> c.getName().equals(e[1]))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Category not found: " + e[1]));

            Subcategory sub = new Subcategory();
            sub.setName((String) e[0]);
            sub.setCategory(category);
            sub.setActive((Boolean) e[2]);
            subcategoryRepository.save(sub);
        }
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

        // name, description, status, productType, category name, subcategory name
        Object[][] products = {
                {"Winter Tyre Set 22.5\"", "Heavy-duty winter tyres for trucks.",   ProductStatus.ACTIVE, ProductType.PHYSICAL, "Tyres",       "Truck Tyres"},
                {"Summer Tyre Set 22.5\"", "Standard summer tyres for trucks.",     ProductStatus.ACTIVE, ProductType.PHYSICAL, "Tyres",       "Truck Tyres"},
                {"Alloy Rim Set 22.5\"",   "Lightweight alloy rims for trailers.",  ProductStatus.ACTIVE, ProductType.PHYSICAL, "Rims",        "Alloy Rims"},
                {"Annual Maintenance",     "Full vehicle maintenance package.",      ProductStatus.ACTIVE, ProductType.SERVICE,  "Maintenance", "Oil & Fluids"},
                {"Brake Service",         "Full brake inspection and replacement.", ProductStatus.ACTIVE, ProductType.SERVICE,  "Maintenance", "Brake Service"},
                {"Road Inspection",       "Roadworthiness inspection service.",     ProductStatus.DRAFT,  ProductType.SERVICE,  "Inspection",  "Annual Check"},
                {"Fleet Insurance Policy","Comprehensive fleet insurance.",          ProductStatus.ACTIVE, ProductType.DOCUMENT, "Insurance",   "Comprehensive"},
                {"Third-Party Policy",    "Basic third-party liability insurance.", ProductStatus.ACTIVE, ProductType.DOCUMENT, "Insurance",   "Third-Party"},
        };

        for (Object[] p : products) {
            String categoryName    = (String) p[4];
            String subcategoryName = (String) p[5];

            Category category = categoryRepository.findAll().stream()
                    .filter(c -> c.getName().equals(categoryName))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Category not found: " + categoryName));

            Subcategory subcategory = subcategoryRepository.findByNameAndCategoryId(subcategoryName, category.getId())
                    .orElseThrow(() -> new RuntimeException("Subcategory not found: " + subcategoryName));

            Product product = new Product();
            product.setName((String) p[0]);
            product.setDescription((String) p[1]);
            product.setStatus((ProductStatus) p[2]);
            product.setProductType((ProductType) p[3]);
            product.setCategory(category);
            product.setSubcategory(subcategory);
            productRepository.save(product);
        }
    }

    private void seedProductDepots() {
        if (productDepotRepository.count() > 0) return;

        List<Depot> depots = depotRepository.findAll();
        List<Product> products = productRepository.findAll();

        // product index, depot index, available, stock, offeringMode, cost, price
        Object[][] entries = {
            // Winter Tyre Set
            {0, 0, true,  120L, OfferingMode.MANDATORY,  80.00,  120.00},
            {0, 2, true,   45L, OfferingMode.OPT_IN,     80.00,  115.00},
            {0, 4, false,   0L, OfferingMode.OPT_OUT,    80.00,  110.00},
            // Summer Tyre Set
            {1, 1, true,   60L, OfferingMode.MANDATORY,  75.00,  110.00},
            {1, 3, true,   30L, OfferingMode.OPT_IN,     75.00,  105.00},
            {1, 6, false,   0L, OfferingMode.OPT_OUT,    75.00,  100.00},
            // Alloy Rim Set
            {2, 0, true,   25L, OfferingMode.OPT_IN,    120.00,  200.00},
            {2, 5, true,   10L, OfferingMode.OPT_OUT,   120.00,  195.00},
            // Annual Maintenance
            {3, 0, true,   15L, OfferingMode.OPT_IN,    200.00,  350.00},
            {3, 2, true,    8L, OfferingMode.OPT_OUT,   200.00,  340.00},
            // Brake Service
            {4, 1, false,   0L, OfferingMode.OPT_IN,    150.00,  250.00},
            {4, 5, true,   20L, OfferingMode.OPT_OUT,   150.00,  240.00},
            // Road Inspection
            {5, 1, false,   0L, OfferingMode.OPT_IN,    100.00,  175.00},
            // Fleet Insurance Policy
            {6, 0, true,   50L, OfferingMode.MANDATORY,  500.00, 800.00},
            {6, 3, true,   25L, OfferingMode.MANDATORY,  500.00, 790.00},
            {6, 6, false,   0L, OfferingMode.OPT_IN,    500.00,  780.00},
            // Third-Party Policy
            {7, 0, true,   40L, OfferingMode.MANDATORY,  300.00, 480.00},
            {7, 4, true,   18L, OfferingMode.OPT_IN,    300.00,  470.00},
        };

        for (Object[] e : entries) {
            Product product = products.get((int) e[0]);
            Depot depot     = depots.get((int) e[1]);

            ProductDepot pd = new ProductDepot();
            pd.setId(new ProductDepotId(product.getId(), depot.getId()));
            pd.setProduct(product);
            pd.setDepot(depot);
            pd.setAvailable((Boolean) e[2]);
            pd.setStockQuantity((Long) e[3]);
            pd.setOfferingMode((OfferingMode) e[4]);
            pd.setCost(BigDecimal.valueOf((Double) e[5]));
            pd.setPrice(BigDecimal.valueOf((Double) e[6]));

            productDepotRepository.save(pd);
        }
    }
}