package com.shop.storage.internal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Внутрішній клас модуля shop.storage.
 * Клас public, але пакет не вказаний в exports, тому з інших модулів його не видно.
 * Список синхронізований, бо до нього можуть звертатися кілька потоків одночасно.
 */
public class SynchronizedStore<T> {
    private final List<T> items = Collections.synchronizedList(new ArrayList<>());

    public void put(T item) {
        items.add(item);
    }

    public List<T> snapshot() {
        synchronized (items) {
            return List.copyOf(items);
        }
    }

    public int size() {
        return items.size();
    }
}
