package com.site.product_service.config;

import com.site.product_service.entity.Product;
import com.site.product_service.repo.ProductRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Puts a few products in the "products" table the first time the service starts,
// so GET /api/products returns something straight away.
@Component
public class ProductDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ProductDataLoader.class);

    private final ProductRepo productRepo;

    public ProductDataLoader(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    @Override
    public void run(String... args) {
        if (this.productRepo.count() > 0) {
            return;   // already filled, don't add duplicates
        }

        List<Product> products = List.of(
                new Product("Laptop", "Computer", 55000, 15),
                new Product("Phone", "Phone", 18000, 40),
                new Product("Samsung", "Phone", 24000, 60),
                new Product("iPhone", "Phone", 95000, 10),
                new Product("Tablet", "Computer", 32000, 12),
                new Product("Monitor", "Computer", 21000, 20),
                new Product("Mouse", "Accessory", 800, 100),
                new Product("Headphones", "Accessory", 3500, 35)
        );
        this.productRepo.saveAll(products);
        log.info("Added {} sample products to product_db.products", products.size());
    }
}
