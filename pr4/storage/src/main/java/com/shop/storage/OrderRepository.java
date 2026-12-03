package com.shop.storage;

import com.shop.products.Product;
import com.shop.storage.internal.SynchronizedStore;

import java.util.List;

/**
 * Сховище замовлень. Працює лише з Product та його підтипами (T extends Product).
 * Саме зберігання робить внутрішній клас SynchronizedStore, який не видно з інших модулів.
 */
public class OrderRepository<T extends Product> {
    private final SynchronizedStore<T> store = new SynchronizedStore<>();

    public void add(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Не можна додати порожнє (null) замовлення");
        }
        store.put(item);
    }

    /** Повертає копію списку, тому змінити сховище ззовні неможливо. */
    public List<T> getAll() {
        return store.snapshot();
    }

    /** Фільтрація за типом товару: findByType(Electronics.class) поверне лише електроніку. */
    public <R extends T> List<R> findByType(Class<R> type) {
        if (type == null) {
            throw new IllegalArgumentException("Тип товару не вказано");
        }
        return store.snapshot().stream()
                .filter(type::isInstance)   // посилання на метод
                .map(type::cast)
                .toList();
    }

    public int size() {
        return store.size();
    }
}
