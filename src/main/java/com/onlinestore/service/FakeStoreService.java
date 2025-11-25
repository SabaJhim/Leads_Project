package com.onlinestore.service;

import com.onlinestore.model.Product;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class FakeStoreService {

    @Value("${fakestore.api.url}")
    private String apiBaseUrl;

    private final RestTemplate restTemplate;

    public FakeStoreService() {
        this.restTemplate = new RestTemplate();
    }

    public List<Product> getAllProducts() {
        ResponseEntity<Product[]> response = restTemplate.getForEntity(
                apiBaseUrl + "/products",
                Product[].class
        );
        return Arrays.asList(response.getBody());
    }

    public Product getProductById(Long id) {
        return restTemplate.getForObject(
                apiBaseUrl + "/products/" + id,
                Product.class
        );
    }

    public List<Product> getProductsByCategory(String category) {
        ResponseEntity<Product[]> response = restTemplate.getForEntity(
                apiBaseUrl + "/products/category/" + category,
                Product[].class
        );
        return Arrays.asList(response.getBody());
    }

    public List<String> getAllCategories() {
        ResponseEntity<String[]> response = restTemplate.getForEntity(
                apiBaseUrl + "/products/categories",
                String[].class
        );
        return Arrays.asList(response.getBody());
    }

    // Note: FakeStore API doesn't persist POST/PUT/DELETE operations
    // These methods are kept for compatibility but actual persistence
    // is handled by ProductStorageService
    public Product createProduct(Product product) {
        // FakeStore API returns a response but doesn't persist
        // This is handled by ProductStorageService instead
        return product;
    }

    public Product updateProduct(Long id, Product product) {
        // FakeStore API doesn't persist updates
        // This is handled by ProductStorageService instead
        return product;
    }

    public void deleteProduct(Long id) {
        // FakeStore API doesn't persist deletes
        // This is handled by ProductStorageService instead
    }
}

