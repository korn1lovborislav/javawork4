package com.shop.products;

import lombok.Builder;
import lombok.Getter;

@Getter
public class Clothing extends Product {
    private final String size;

    @Builder   // Lombok генерує Clothing.builder().name(...).size(...).price(...).build()
    public Clothing(String name, String size, double price) {
        super(name, price);
        this.size = size;
    }

    @Override
    public String getType() {
        return "Одяг";
    }

    @Override
    public String toString() {
        return super.toString() + ", розмір " + size;
    }
}
