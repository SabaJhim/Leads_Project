package com.onlinestore.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents partial updates to a FakeStore product
 * Only stores fields that have been updated by the user
 */
public class ProductUpdate {
    private Long productId;
    private Map<String, Object> updatedFields;

    public ProductUpdate() {
        this.updatedFields = new HashMap<>();
    }

    public ProductUpdate(Long productId) {
        this.productId = productId;
        this.updatedFields = new HashMap<>();
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Map<String, Object> getUpdatedFields() {
        return updatedFields;
    }

    public void setUpdatedFields(Map<String, Object> updatedFields) {
        this.updatedFields = updatedFields;
    }

    public void setField(String fieldName, Object value) {
        if (value != null && !value.toString().trim().isEmpty()) {
            updatedFields.put(fieldName, value);
        }
    }

    public Object getField(String fieldName) {
        return updatedFields.get(fieldName);
    }

    public boolean hasField(String fieldName) {
        return updatedFields.containsKey(fieldName);
    }

    public boolean isEmpty() {
        return updatedFields.isEmpty();
    }
}

