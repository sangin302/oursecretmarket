package com.a306.osm.domain.product.entity;

public enum ProductType {
    MANITO("MANITO"),
    ITEM("ITEM");

    private final String description;

    ProductType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}