package com.a306.osm.domain.product.entity;

public enum ProductCategory {
    STATIONERY("STATIONERY"),
    CLOTHING("CLOTHING"),
    HOBBIES("HOBBIES"),
    BEAUTY("BEAUTY"),
    BOOKS("BOOKS"),
    OTHERS("OTHERS");

    private final String description;

    ProductCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}