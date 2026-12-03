package com.shop.products;

import lombok.Getter;

/** Базовий клас товару. Узагальнення в системі обмежені типом Product: <T extends Product>. */
@Getter
public abstract class Product {
    protected final String name;
    protected final double price;

    protected Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    /** Тип товару, наприклад "Одяг" чи "Електроніка". */
    public abstract String getType();

    @Override
    public String toString() {
        return String.format("%s '%s' (%.2f грн)", getType(), name, price);
    }
}
