package com.onlinestore.service;

import com.onlinestore.model.Product;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class ProductStorageService {

    // In-memory storage for user-created products
    // This persists for the lifetime of the application (until server restart)
    // Products will remain as long as the server is running
    private final Map<Long, Product> customProducts = new ConcurrentHashMap<>();
    
    // Storage for partial updates to FakeStore products
    // Key: Original FakeStore product ID, Value: Only the fields that were updated
    // Unupdated fields will be retrieved from FakeStore API
    private final Map<Long, com.onlinestore.model.ProductUpdate> fakeStorePartialUpdates = new ConcurrentHashMap<>();
    
    // Storage for deleted product IDs (soft delete)
    // Products with IDs in this set will not be displayed
    private final Set<Long> deletedProductIds = ConcurrentHashMap.newKeySet();
    
    private final AtomicLong nextId = new AtomicLong(10000); // Start from 10000 to avoid conflicts with FakeStore API IDs

    /**
     * Add a custom product to in-memory storage
     * Only adds products with ID >= 10000 (new custom products)
     * Never adds FakeStore product overrides here
     */
    public Product addProduct(Product product) {
        // Ensure we never accidentally add a FakeStore product override to customProducts
        if (product.getId() != null && product.getId() < 10000) {
            throw new IllegalArgumentException("Cannot add FakeStore product (ID < 10000) as custom product. Use updateProduct to create an override.");
        }
        
        Long id = nextId.getAndIncrement();
        product.setId(id);
        customProducts.put(id, product);
        return product;
    }

    /**
     * Update a custom product or store partial updates for a FakeStore product
     * For FakeStore products: Only stores fields that were actually updated
     * For custom products: Full update as normal
     */
    public Product updateProduct(Long id, Product product, Product originalProduct) {
        if (product == null || id == null) {
            return null;
        }
        
        // If it's a custom product (ID >= 10000), do full update
        if (id >= 10000 && customProducts.containsKey(id)) {
            product.setId(id);
            customProducts.put(id, product);
            return product;
        }
        
        // If it's a FakeStore product (ID < 10000), store only updated fields
        if (id < 10000) {
            com.onlinestore.model.ProductUpdate partialUpdate = new com.onlinestore.model.ProductUpdate(id);
            
            // Compare each field and only store if it changed
            if (originalProduct != null) {
                if (product.getTitle() != null && !product.getTitle().equals(originalProduct.getTitle())) {
                    partialUpdate.setField("title", product.getTitle());
                }
                if (product.getPrice() != null && !product.getPrice().equals(originalProduct.getPrice())) {
                    partialUpdate.setField("price", product.getPrice());
                }
                if (product.getDescription() != null && !product.getDescription().equals(originalProduct.getDescription())) {
                    partialUpdate.setField("description", product.getDescription());
                }
                if (product.getCategory() != null && !product.getCategory().equals(originalProduct.getCategory())) {
                    partialUpdate.setField("category", product.getCategory());
                }
                if (product.getImage() != null && !product.getImage().equals(originalProduct.getImage())) {
                    partialUpdate.setField("image", product.getImage());
                }
            } else {
                // If no original provided, store all non-null fields
                if (product.getTitle() != null) partialUpdate.setField("title", product.getTitle());
                if (product.getPrice() != null) partialUpdate.setField("price", product.getPrice());
                if (product.getDescription() != null) partialUpdate.setField("description", product.getDescription());
                if (product.getCategory() != null) partialUpdate.setField("category", product.getCategory());
                if (product.getImage() != null) partialUpdate.setField("image", product.getImage());
            }
            
            // Only store if there are actual updates
            if (!partialUpdate.isEmpty()) {
                fakeStorePartialUpdates.put(id, partialUpdate);
            }
            
            // Return merged product (original + updates)
            return mergePartialUpdateWithOriginal(id, originalProduct);
        }
        
        return null; // Product not found
    }
    
    /**
     * Merge partial updates with original FakeStore product
     */
    public Product mergePartialUpdateWithOriginal(Long id, Product original) {
        if (original == null) {
            return null;
        }
        
        Product merged = new Product();
        merged.setId(original.getId());
        merged.setTitle(original.getTitle());
        merged.setPrice(original.getPrice());
        merged.setDescription(original.getDescription());
        merged.setCategory(original.getCategory());
        merged.setImage(original.getImage());
        merged.setRating(original.getRating());
        
        // Apply partial updates
        com.onlinestore.model.ProductUpdate partialUpdate = fakeStorePartialUpdates.get(id);
        if (partialUpdate != null) {
            if (partialUpdate.hasField("title")) {
                merged.setTitle((String) partialUpdate.getField("title"));
            }
            if (partialUpdate.hasField("price")) {
                merged.setPrice((Double) partialUpdate.getField("price"));
            }
            if (partialUpdate.hasField("description")) {
                merged.setDescription((String) partialUpdate.getField("description"));
            }
            if (partialUpdate.hasField("category")) {
                merged.setCategory((String) partialUpdate.getField("category"));
            }
            if (partialUpdate.hasField("image")) {
                merged.setImage((String) partialUpdate.getField("image"));
            }
        }
        
        return merged;
    }

    /**
     * Soft delete a product - stores the ID in deletedProductIds
     * The product will not be shown when displaying products
     */
    public boolean deleteProduct(Long id) {
        if (id == null) {
            return false;
        }
        
        // Add to deleted products set (soft delete)
        deletedProductIds.add(id);
        
        // Also remove partial updates if it's a FakeStore product
        if (id < 10000) {
            fakeStorePartialUpdates.remove(id);
        }
        
        // Note: We don't remove from customProducts to allow potential restore
        // The product just won't be displayed due to filtering
        
        return true;
    }
    
    /**
     * Check if a product is deleted (soft delete)
     */
    public boolean isProductDeleted(Long id) {
        return deletedProductIds.contains(id);
    }
    
    /**
     * Restore a deleted product (remove from deleted list)
     */
    public boolean restoreProduct(Long id) {
        return deletedProductIds.remove(id);
    }

    /**
     * Get a custom product by ID
     * For FakeStore products, returns null (should fetch from FakeStore API and merge)
     */
    public Product getCustomProductById(Long id) {
        return customProducts.get(id);
    }
    
    /**
     * Get partial updates for a FakeStore product
     */
    public com.onlinestore.model.ProductUpdate getPartialUpdate(Long id) {
        return fakeStorePartialUpdates.get(id);
    }
    
    /**
     * Check if a FakeStore product has partial updates
     */
    public boolean hasPartialUpdate(Long id) {
        return fakeStorePartialUpdates.containsKey(id);
    }

    /**
     * Get all custom products (only new products, not FakeStore partial updates)
     * This only returns products from customProducts map (ID >= 10000)
     */
    public List<Product> getAllCustomProducts() {
        return customProducts.values().stream()
                .filter(p -> p != null && p.getId() != null && p.getId() >= 10000)
                .collect(Collectors.toList());
    }

    /**
     * Get custom products by category
     */
    public List<Product> getCustomProductsByCategory(String category) {
        return customProducts.values().stream()
                .filter(p -> p.getCategory() != null && p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    /**
     * Check if a product ID belongs to a custom product
     */
    public boolean isCustomProduct(Long id) {
        return customProducts.containsKey(id);
    }

    /**
     * Merge FakeStore products with custom products
     * Applies partial updates to FakeStore products
     * Filters out deleted products (soft delete)
     * Ensures no duplicates - each product ID appears only once
     */
    public List<Product> mergeProducts(List<Product> fakeStoreProducts) {
        // Use a map to ensure unique products by ID - this prevents duplicates
        Map<Long, Product> productMap = new LinkedHashMap<>();
        
        // First, process all FakeStore products (apply partial updates if they exist)
        for (Product fakeStoreProduct : fakeStoreProducts) {
            if (fakeStoreProduct == null || fakeStoreProduct.getId() == null) {
                continue; // Skip invalid products
            }
            
            Long productId = fakeStoreProduct.getId();
            
            // Skip if product is deleted (soft delete)
            if (deletedProductIds.contains(productId)) {
                continue;
            }
            
            // Check if there are partial updates for this FakeStore product
            com.onlinestore.model.ProductUpdate partialUpdate = fakeStorePartialUpdates.get(productId);
            
            if (partialUpdate != null && !partialUpdate.isEmpty()) {
                // Merge partial updates with original FakeStore product
                Product merged = mergePartialUpdateWithOriginal(productId, fakeStoreProduct);
                productMap.put(productId, merged);
            } else {
                // Use the original FakeStore product (no updates exist)
                productMap.put(productId, fakeStoreProduct);
            }
        }
        
        // Add all custom products (new products with ID >= 10000)
        for (Product customProduct : getAllCustomProducts()) {
            if (customProduct == null || customProduct.getId() == null) {
                continue; // Skip invalid products
            }
            
            Long productId = customProduct.getId();
            
            // Skip if product is deleted (soft delete)
            if (deletedProductIds.contains(productId)) {
                continue;
            }
            
            // Only add if it's a new custom product (ID >= 10000) and not already in map
            if (productId >= 10000 && !productMap.containsKey(productId)) {
                productMap.put(productId, customProduct);
            }
        }
        
        return new ArrayList<>(productMap.values());
    }

    /**
     * Merge products filtered by category
     * Applies partial updates to FakeStore products
     * Filters out deleted products (soft delete)
     * Ensures no duplicates - each product ID appears only once
     */
    public List<Product> mergeProductsByCategory(List<Product> fakeStoreProducts, String category) {
        // Use a map to ensure unique products by ID
        Map<Long, Product> productMap = new LinkedHashMap<>();
        
        // Apply partial updates to FakeStore products
        for (Product fakeStoreProduct : fakeStoreProducts) {
            if (fakeStoreProduct == null || fakeStoreProduct.getId() == null) {
                continue;
            }
            
            Long productId = fakeStoreProduct.getId();
            
            // Skip if product is deleted (soft delete)
            if (deletedProductIds.contains(productId)) {
                continue;
            }
            
            com.onlinestore.model.ProductUpdate partialUpdate = fakeStorePartialUpdates.get(productId);
            
            if (partialUpdate != null && !partialUpdate.isEmpty()) {
                // Merge partial updates with original
                Product merged = mergePartialUpdateWithOriginal(productId, fakeStoreProduct);
                // Check if category matches (could have been updated)
                String finalCategory = merged.getCategory();
                if (finalCategory != null && finalCategory.equalsIgnoreCase(category)) {
                    productMap.put(productId, merged);
                }
            } else {
                // Use original FakeStore product (category already filtered by API)
                productMap.put(productId, fakeStoreProduct);
            }
        }
        
        // Add custom products in the same category
        for (Product customProduct : getCustomProductsByCategory(category)) {
            Long productId = customProduct.getId();
            
            // Skip if product is deleted (soft delete)
            if (deletedProductIds.contains(productId)) {
                continue;
            }
            
            if (productId >= 10000 && !productMap.containsKey(productId)) {
                productMap.put(productId, customProduct);
            }
        }
        
        return new ArrayList<>(productMap.values());
    }
}

