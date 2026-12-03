package com.shop.processing.internal;

import com.shop.processing.OrderProcessingException;
import com.shop.products.Product;

/**
 * Внутрішній клас модуля shop.processing. Пакет не експортується,
 * тому з модуля shop.app його не можна імпортувати — помилка компіляції.
 */
public final class PriceValidator {

    private PriceValidator() {
    }

    public static <T extends Product> void validate(T product) {
        if (product.getPrice() <= 0) {
            throw new OrderProcessingException(
                    "Некоректна ціна у товару '" + product.getName() + "': " + product.getPrice());
        }
    }
}
