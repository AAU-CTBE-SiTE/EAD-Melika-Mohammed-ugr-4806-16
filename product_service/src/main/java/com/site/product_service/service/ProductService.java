package com.site.product_service.service;

import com.site.product_service.entity.Product;
import com.site.product_service.repo.ProductRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepo productRepo;

    public ProductService(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    // save product
    public Product saveProduct(Product product) {
        return this.productRepo.save(product);
    }

    // get all products
    public List<Product> getAllProducts() {
        return this.productRepo.findAll();
    }

    // get product by id (404 if it doesn't exist)
    public Product getProductById(Long id) {
        return this.productRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found with id: " + id));
    }

    // get products in one category, e.g. "Phone"
    public List<Product> getProductsByCategory(String category) {
        return this.productRepo.findByCategoryIgnoreCase(category);
    }

    // update product
    public Product updateProduct(Long id, Product product) {
        Product existing = getProductById(id);
        existing.setName(product.getName());
        existing.setCategory(product.getCategory());
        existing.setPrice(product.getPrice());
        existing.setStock(product.getStock());
        return this.productRepo.save(existing);
    }

    // delete product
    public void deleteProduct(Long id) {
        Product existing = getProductById(id);
        this.productRepo.delete(existing);
    }
}
