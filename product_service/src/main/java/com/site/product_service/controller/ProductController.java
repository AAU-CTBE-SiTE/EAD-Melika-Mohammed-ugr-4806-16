package com.site.product_service.controller;

import com.site.product_service.entity.Product;
import com.site.product_service.service.ProductService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // save product
    // POST http://localhost:8080/api/products   (through the API Gateway)
    @PostMapping
    public Product saveProduct(@RequestBody Product product) {
        return this.productService.saveProduct(product);
    }

    // get all products
    // GET http://localhost:8080/api/products
    @GetMapping
    public List<Product> getAllProducts() {
        return this.productService.getAllProducts();
    }

    // get product by id
    // GET http://localhost:8080/api/products/{id}
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable("id") Long id) {
        return this.productService.getProductById(id);
    }

    // get products by category
    // GET http://localhost:8080/api/products/category/{category}
    @GetMapping("/category/{category}")
    public List<Product> getProductsByCategory(@PathVariable("category") String category) {
        return this.productService.getProductsByCategory(category);
    }

    // update product
    // PUT http://localhost:8080/api/products/{id}
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable("id") Long id, @RequestBody Product product) {
        return this.productService.updateProduct(id, product);
    }

    // delete product
    // DELETE http://localhost:8080/api/products/{id}
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable("id") Long id) {
        this.productService.deleteProduct(id);
        return "Product deleted with id: " + id;
    }
}
