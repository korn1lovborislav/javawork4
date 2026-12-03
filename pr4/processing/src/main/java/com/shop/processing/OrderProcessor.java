package com.shop.processing;

import com.shop.processing.internal.PriceValidator;
import com.shop.products.Product;
import com.shop.threads.ThreadManager;

import java.util.List;
import java.util.concurrent.Future;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Обробник замовлень. T extends Product — обробляє лише товари (Product і підтипи).
 * Кожне замовлення обробляється в окремому потоці через ThreadManager.
 */
public class OrderProcessor<T extends Product> {
    private final ThreadManager threadManager;

    public OrderProcessor(ThreadManager threadManager) {
        this.threadManager = threadManager;
    }

    /**
     * filter — лямбда для відбору замовлень (наприклад p -> p.getPrice() > 0),
     * priceFunction — посилання на метод для розрахунку ціни (наприклад OrderProcessor::applyDiscount).
     */
    public List<Future<?>> processAll(List<? extends T> orders,
                                      Predicate<? super T> filter,
                                      Function<? super T, Double> priceFunction) {
        if (orders == null || orders.isEmpty()) {
            throw new OrderProcessingException("Список замовлень порожній");
        }
        return threadManager.submitAll(orders, filter, order -> processSingle(order, priceFunction));
    }

    private void processSingle(T order, Function<? super T, Double> priceFunction) {
        try {
            PriceValidator.validate(order);
            double finalPrice = priceFunction.apply(order);
            System.out.printf("[%s] Оброблено: %s -> до сплати %.2f грн%n",
                    Thread.currentThread().getName(), order, finalPrice);
        } catch (OrderProcessingException e) {
            System.out.printf("[%s] Помилка: %s%n", Thread.currentThread().getName(), e.getMessage());
        }
    }

    /** Знижка 10% — використовується як посилання на метод OrderProcessor::applyDiscount. */
    public static double applyDiscount(Product p) {
        return p.getPrice() * 0.9;
    }

    /** Ціна без змін — OrderProcessor::fullPrice. */
    public static double fullPrice(Product p) {
        return p.getPrice();
    }

    /**
     * Безпечне приведення типу в узагальненому методі.
     * Якщо товар не того типу — замість ClassCastException кидаємо власне виключення.
     */
    public static <R extends Product> R castTo(Product product, Class<R> type) {
        try {
            return type.cast(product);
        } catch (ClassCastException e) {
            throw new OrderProcessingException(
                    product.getName() + " не є типом " + type.getSimpleName(), e);
        }
    }
}
