package com.basworld_backend.config;

import com.basworld_backend.entity.*;
import com.basworld_backend.entity.enums.Status;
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
    private final RuleConditionRepository ruleConditionRepository;
    private final RuleConditionOptionRepository ruleConditionOptionRepository;

    public DataLoader(
            CountryRepository countryRepository,
            CategoryRepository categoryRepository,
            SubcategoryRepository subcategoryRepository,
            DepotRepository depotRepository,
            ProductRepository productRepository,
            ProductDepotRepository productDepotRepository,
            RuleConditionRepository ruleConditionRepository,
            RuleConditionOptionRepository ruleConditionOptionRepository
    ) {
        this.countryRepository = countryRepository;
        this.categoryRepository = categoryRepository;
        this.subcategoryRepository = subcategoryRepository;
        this.depotRepository = depotRepository;
        this.productRepository = productRepository;
        this.productDepotRepository = productDepotRepository;
        this.ruleConditionRepository = ruleConditionRepository;
        this.ruleConditionOptionRepository = ruleConditionOptionRepository;
    }

    @Override
    public void run(String... args) {
        seedCountries();
        seedCategories();
        seedSubcategories();
        seedDepots();
        seedProducts();
        seedProductDepots();
        seedRuleConditions();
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
            country.setStatus(Status.ACTIVE);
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
        category.setStatus(Status.ACTIVE);
        category.setProductType(productType);
        categoryRepository.save(category);
    }

    private void seedSubcategories() {
        if (subcategoryRepository.count() > 0) return;

        Object[][] entries = {
            {"Truck Tyres",        "Tyres",       true},
            {"Bus Tyres",          "Tyres",       true},
            {"Off-Road Tyres",     "Tyres",       false},
            {"Steel Rims",         "Rims",        true},
            {"Alloy Rims",         "Rims",        true},
            {"Lead-Acid",          "Batteries",   true},
            {"Lithium-Ion",        "Batteries",   true},
            {"Oil & Fluids",       "Maintenance", true},
            {"Brake Service",      "Maintenance", true},
            {"Annual Check",       "Inspection",  true},
            {"Pre-Trip Check",     "Inspection",  true},
            {"Third-Party",        "Insurance",   true},
            {"Comprehensive",      "Insurance",   true},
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
            sub.setStatus((Boolean) e[2] ? Status.ACTIVE : Status.DRAFT);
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
            depot.setStatus(Status.ACTIVE);
            depotRepository.save(depot);
        }
    }

    private void seedProducts() {
        if (productRepository.count() > 0) return;

        Object[][] products = {
                {"Winter Tyre Set 22.5\"", "Heavy-duty winter tyres for trucks.",   Status.ACTIVE, ProductType.PHYSICAL, "Tyres",       "Truck Tyres"},
                {"Summer Tyre Set 22.5\"", "Standard summer tyres for trucks.",     Status.ACTIVE, ProductType.PHYSICAL, "Tyres",       "Truck Tyres"},
                {"Alloy Rim Set 22.5\"",   "Lightweight alloy rims for trailers.",  Status.ACTIVE, ProductType.PHYSICAL, "Rims",        "Alloy Rims"},
                {"Annual Maintenance",     "Full vehicle maintenance package.",      Status.ACTIVE, ProductType.SERVICE,  "Maintenance", "Oil & Fluids"},
                {"Brake Service",         "Full brake inspection and replacement.", Status.ACTIVE, ProductType.SERVICE,  "Maintenance", "Brake Service"},
                {"Road Inspection",       "Roadworthiness inspection service.",     Status.DRAFT,  ProductType.SERVICE,  "Inspection",  "Annual Check"},
                {"Fleet Insurance Policy","Comprehensive fleet insurance.",          Status.ACTIVE, ProductType.DOCUMENT, "Insurance",   "Comprehensive"},
                {"Third-Party Policy",    "Basic third-party liability insurance.", Status.ACTIVE, ProductType.DOCUMENT, "Insurance",   "Third-Party"},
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
            product.setStatus((Status) p[2]);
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

        Object[][] entries = {
            {0, 0, true,  120L,  80.00, 120.00},
            {0, 2, true,   45L,  80.00, 115.00},
            {0, 4, false,   0L,  80.00, 110.00},
            {1, 1, true,   60L,  75.00, 110.00},
            {1, 3, true,   30L,  75.00, 105.00},
            {1, 6, false,   0L,  75.00, 100.00},
            {2, 0, true,   25L, 120.00, 200.00},
            {2, 5, true,   10L, 120.00, 195.00},
            {3, 0, true,   15L, 200.00, 350.00},
            {3, 2, true,    8L, 200.00, 340.00},
            {4, 1, false,   0L, 150.00, 250.00},
            {4, 5, true,   20L, 150.00, 240.00},
            {5, 1, false,   0L, 100.00, 175.00},
            {6, 0, true,   50L, 500.00, 800.00},
            {6, 3, true,   25L, 500.00, 790.00},
            {6, 6, false,   0L, 500.00, 780.00},
            {7, 0, true,   40L, 300.00, 480.00},
            {7, 4, true,   18L, 300.00, 470.00},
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
            pd.setCost(BigDecimal.valueOf((Double) e[4]));
            pd.setPrice(BigDecimal.valueOf((Double) e[5]));
            productDepotRepository.save(pd);
        }
    }

    private void seedRuleConditions() {
        if (ruleConditionRepository.count() > 0) return;

        seedCondition("Brand", new String[][]{
                {"volvo",        "Volvo"},
                {"daf",          "DAF"},
                {"scania",       "Scania"},
                {"man",          "MAN"},
                {"mercedes",     "Mercedes-Benz"},
                {"iveco",        "Iveco"},
                {"renault",      "Renault Trucks"},
                {"ford",         "Ford Trucks"},
        });

        seedCondition("Supplier", new String[][]{
                {"tyre_pro",    "TyrePro Europe"},
                {"fleet_nl",    "FleetSupply NL"},
                {"euro_truck",  "EuroTruck Parts"},
                {"roadmaster",  "RoadMaster Supply"},
                {"heavyduty",   "HeavyDuty Direct"},
        });

        seedCondition("Vehicle Type", new String[][]{
                {"light_commercial",  "Light Commercial Vehicle"},
                {"truck",             "Truck"},
                {"tractorhead",       "Tractorhead"},
                {"trailer",           "Trailer"},
                {"construction",      "Construction Equipment"},
        });
    }

    private void seedCondition(String displayName, String[][] options) {
        RuleCondition condition = new RuleCondition();
        condition.setDisplayName(displayName);
        RuleCondition saved = ruleConditionRepository.save(condition);

        for (String[] opt : options) {
            RuleConditionOption option = new RuleConditionOption();
            option.setRuleCondition(saved);
            option.setValue(opt[0]);
            option.setDisplayName(opt[1]);
            ruleConditionOptionRepository.save(option);
        }
    }
}
