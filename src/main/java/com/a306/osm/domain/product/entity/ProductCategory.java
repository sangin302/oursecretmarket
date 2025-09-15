package com.a306.osm.domain.product.entity;

public enum ProductCategory {
    SCHOOL_SUPPLIES("학용품"),
    CLOTHING("의류"),
    HOBBY("취미"),
    BEAUTY("미용"),
    BOOKS("도서"),
    ETC("기타");

    private final String description;

    ProductCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}