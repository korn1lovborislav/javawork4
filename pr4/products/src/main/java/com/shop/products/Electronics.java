package com.shop.products;

import lombok.Builder;
import lombok.Getter;

@Getter
public class Electronics extends Product {
    private final String model;

    @Builder   // Lombok генерує Electronics.builder().name(...).model(...).price(...).build()
    public Electronics(String name, String model, double price) {
        super(name, price);
        this.model = model;
    }

    @Override
    public String getType() {
        return "Електроніка";
    }

    @Override
    public String toString() {
        return super.toString() + ", модель " + model;
    }
}
