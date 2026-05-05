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
    private final DepotRepository depotRepository;
    private final ProductRepository productRepository;
    private final ProductDepotRepository productDepotRepository;

    public DataLoader(
            CountryRepository countryRepository,
            CategoryRepository categoryRepository,
            DepotRepository depotRepository,
            ProductRepository productRepository,
            ProductDepotRepository productDepotRepository
    ) {
        this.countryRepository = countryRepository;
        this.categoryRepository = categoryRepository;
        this.depotRepository = depotRepository;
        this.productRepository = productRepository;
        this.productDepotRepository = productDepotRepository;
    }

    @Override
    public void run(String... args) {
        seedCountries();
        seedCategories();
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

        Category tyres       = categoryRepository.findByProductType(ProductType.PHYSICAL).get(0);
        Category maintenance = categoryRepository.findByProductType(ProductType.SERVICE).get(0);
        Category insurance   = categoryRepository.findByProductType(ProductType.DOCUMENT).get(0);

        Object[][] products = {
                {"Winter Tyre Set 22.5\"",  "Heavy-duty winter tyres for trucks.",  ProductStatus.ACTIVE, ProductType.PHYSICAL, tyres},
                {"Summer Tyre Set 22.5\"",  "Standard summer tyres for trucks.",    ProductStatus.ACTIVE, ProductType.PHYSICAL, tyres},
                {"Annual Maintenance",      "Full vehicle maintenance package.",     ProductStatus.ACTIVE, ProductType.SERVICE,  maintenance},
                {"Road Inspection",         "Roadworthiness inspection service.",    ProductStatus.DRAFT,  ProductType.SERVICE,  maintenance},
                {"Fleet Insurance Policy",  "Comprehensive fleet insurance.",        ProductStatus.ACTIVE, ProductType.DOCUMENT, insurance},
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

    private void seedProductDepots() {
        if (productDepotRepository.count() > 0) return;

        List<Depot> depots = depotRepository.findAll();
        List<Product> products = productRepository.findAll();

        // product index, depot index, available, stock, offeringMode, cost, price
        Object[][] entries = {
            {0, 0, true,  120L, OfferingMode.MANDATORY, 80.00,  120.00},
            {0, 2, true,   45L, OfferingMode.OPT_IN,    80.00,  115.00},
            {0, 4, false,   0L, OfferingMode.OPT_OUT,   80.00,  110.00},
            {1, 1, true,   60L, OfferingMode.MANDATORY, 75.00,  110.00},
            {1, 3, true,   30L, OfferingMode.OPT_IN,    75.00,  105.00},
            {1, 6, false,   0L, OfferingMode.OPT_OUT,   75.00,  100.00},
            {2, 0, true,   15L, OfferingMode.OPT_IN,   200.00,  350.00},
            {2, 2, true,    8L, OfferingMode.OPT_OUT,  200.00,  340.00},
            {3, 1, false,   0L, OfferingMode.OPT_IN,   150.00,  250.00},
            {3, 5, true,   20L, OfferingMode.OPT_OUT,  150.00,  240.00},
            {4, 0, true,   50L, OfferingMode.MANDATORY, 500.00, 800.00},
            {4, 3, true,   25L, OfferingMode.MANDATORY, 500.00, 790.00},
            {4, 6, false,   0L, OfferingMode.OPT_IN,   500.00,  780.00},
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