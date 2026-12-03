package com.shop.threads;

import com.shop.threads.internal.NamedThreadFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Пул потоків для паралельної обробки задач. */
public class ThreadManager {
    private final ExecutorService executor;

    public ThreadManager(int threads) {
        if (threads < 1) {
            throw new IllegalArgumentException("Кількість потоків має бути більше 0: " + threads);
        }
        this.executor = Executors.newFixedThreadPool(threads, new NamedThreadFactory("order-worker"));
    }

    /**
     * Для кожного елемента, що проходить фільтр, запускає action в окремому потоці.
     * filter і action передаються як лямбди або посилання на методи.
     */
    public <T> List<Future<?>> submitAll(List<? extends T> items,
                                         Predicate<? super T> filter,
                                         Consumer<? super T> action) {
        List<Future<?>> futures = new ArrayList<>();
        for (T item : items) {
            if (filter.test(item)) {
                futures.add(executor.submit(() -> action.accept(item)));
            }
        }
        return futures;
    }

    /** Чекає завершення всіх задач і зупиняє пул. */
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
