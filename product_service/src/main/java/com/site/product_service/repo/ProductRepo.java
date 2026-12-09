package com.site.product_service.repo;

import com.site.product_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepo extends JpaRepository<Product, Long> {

    // SELECT * FROM products WHERE category = ?
    List<Product> findByCategoryIgnoreCase(String category);
}
