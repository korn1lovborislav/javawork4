package com.shop.threads.internal;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Внутрішній клас модуля shop.threads: дає потокам зрозумілі імена (order-worker-1, -2...).
 * Пакет не експортується, тому інші модулі використовують лише ThreadManager.
 */
public class NamedThreadFactory implements ThreadFactory {
    private final String prefix;
    private final AtomicInteger counter = new AtomicInteger(1);

    public NamedThreadFactory(String prefix) {
        this.prefix = prefix;
    }

    @Override
    public Thread newThread(Runnable task) {
        return new Thread(task, prefix + "-" + counter.getAndIncrement());
    }
}
