package com.onlinestore.controller;

import com.onlinestore.model.Product;
import com.onlinestore.service.FakeStoreService;
import com.onlinestore.service.ProductStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private FakeStoreService fakeStoreService;

    @Autowired
    private ProductStorageService productStorageService;

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        try {
            List<Product> fakeStoreProducts = fakeStoreService.getAllProducts();
            // Merge with custom products stored in memory
            List<Product> allProducts = productStorageService.mergeProducts(fakeStoreProducts);
            return ResponseEntity.ok(allProducts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        try {
            // Check if product is deleted (soft delete)
            if (productStorageService.isProductDeleted(id)) {
                return ResponseEntity.notFound().build();
            }
            
            // If it's a custom product (ID >= 10000)
            if (id >= 10000) {
                Product product = productStorageService.getCustomProductById(id);
                if (product != null) {
                    return ResponseEntity.ok(product);
                }
                return ResponseEntity.notFound().build();
            }
            
            // If it's a FakeStore product (ID < 10000), get from API and merge with partial updates
            Product fakeStoreProduct = fakeStoreService.getProductById(id);
            if (fakeStoreProduct != null) {
                // Merge with partial updates if they exist
                Product merged = productStorageService.mergePartialUpdateWithOriginal(id, fakeStoreProduct);
                return ResponseEntity.ok(merged);
            }
            
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        try {
            List<Product> fakeStoreProducts = fakeStoreService.getProductsByCategory(category);
            // Merge with custom products in the same category
            List<Product> allProducts = productStorageService.mergeProductsByCategory(fakeStoreProducts, category);
            return ResponseEntity.ok(allProducts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        try {
            List<String> categories = fakeStoreService.getAllCategories();
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        try {
            // Store product in memory (FakeStore API doesn't persist)
            Product createdProduct = productStorageService.addProduct(product);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        try {
            // Get the original product to compare changes
            Product originalProduct = null;
            
            if (id >= 10000) {
                // Custom product - get from custom storage
                originalProduct = productStorageService.getCustomProductById(id);
            } else {
                // FakeStore product - get from FakeStore API
                originalProduct = fakeStoreService.getProductById(id);
            }
            
            if (originalProduct == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Update product (stores partial updates for FakeStore, full update for custom)
            Product updatedProduct = productStorageService.updateProduct(id, product, originalProduct);
            if (updatedProduct != null) {
                return ResponseEntity.ok(updatedProduct);
            }
            
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        try {
            // Soft delete - stores the ID, product won't be shown anymore
            // Works for both custom products and FakeStore products
            boolean deleted = productStorageService.deleteProduct(id);
            if (deleted) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

