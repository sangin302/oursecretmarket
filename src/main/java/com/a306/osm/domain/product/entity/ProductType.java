package com.a306.osm.domain.product.entity;

public enum ProductType {
    MANITO("마니또"),
    ITEM("아이템");

    private final String description;

    ProductType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}