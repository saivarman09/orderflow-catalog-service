package com.orderflow.catalog;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String brand,
        String category,
        BigDecimal price,
        int stock,
        String imageUrl) {

    static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getBrand(),
                p.getCategory(), p.getPrice(), p.getStock(), p.getImageUrl());
    }
}
