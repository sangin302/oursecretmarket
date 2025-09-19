package com.a306.osm.domain.comment.entity;

public enum ProductCategory {
    BEAUTY("BEAUTY"),
    BOOKS("BOOKS"),
    CLOTHING("CLOTHING"),
    HOBBIES("HOBBIES"),
    OTHERS("OTHERS"),
    STATIONERY("STATIONERY");

    private final String description;

    ProductCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
