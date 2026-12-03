package com.shop.app;

import com.github.javafaker.Faker;
import com.shop.processing.OrderProcessingException;
import com.shop.processing.OrderProcessor;
import com.shop.products.Clothing;
import com.shop.products.Electronics;
import com.shop.products.Product;
import com.shop.storage.OrderRepository;
import com.shop.threads.ThreadManager;
// import com.shop.processing.internal.PriceValidator;  // НЕ скомпілюється: пакет не експортується

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class Main {

    public static void main(String[] args) {
        setupUtf8Console();
        Faker faker = new Faker(new Locale.Builder().setLanguage("uk").build());

        // 1. Створюємо товари через Builder (Lombok) і заповнюємо їх через JavaFaker
        OrderRepository<Product> repository = new OrderRepository<>();
        for (int i = 0; i < 3; i++) {
            repository.add(Clothing.builder()
                    .name(faker.options().option("Футболка", "Куртка", "Светр", "Джинси", "Сорочка"))
                    .size(faker.options().option("S", "M", "L", "XL"))
                    .price(faker.number().randomDouble(2, 300, 3000))
                    .build());
            repository.add(Electronics.builder()
                    .name(faker.options().option("Смартфон", "Ноутбук", "Навушники", "Планшет"))
                    .model(faker.app().name() + " " + faker.number().numberBetween(1, 20))
                    .price(faker.number().randomDouble(2, 2000, 60000))
                    .build());
        }
        // спеціально некоректний товар, щоб спрацювало виключення
        repository.add(Electronics.builder().name("Брак").model("X").price(-10).build());

        System.out.println("Замовлень у сховищі: " + repository.size());

        ThreadManager threadManager = new ThreadManager(3);
        OrderProcessor<Product> processor = new OrderProcessor<>(threadManager);

        // 2. Обробка всіх замовлень у кількох потоках:
        //    фільтр — лямбда, розрахунок ціни — посилання на метод
        System.out.println("\n--- Усі замовлення (знижка 10%) ---");
        waitAll(processor.processAll(repository.getAll(), p -> p.getPrice() != 0, OrderProcessor::applyDiscount));

        // 3. Фільтрація за типом: лише електроніка
        System.out.println("\n--- Лише електроніка (без знижки) ---");
        List<Electronics> electronics = repository.findByType(Electronics.class);
        OrderProcessor<Electronics> electronicsProcessor = new OrderProcessor<>(threadManager);
        waitAll(electronicsProcessor.processAll(electronics, e -> true, OrderProcessor::fullPrice));

        // 4. Обробка виключень з узагальненими типами
        System.out.println("\n--- Виключення ---");
        Product first = repository.getAll().get(0);
        try {
            Electronics wrong = OrderProcessor.castTo(first, Electronics.class);
            System.out.println("Приведено: " + wrong);
        } catch (OrderProcessingException e) {
            System.out.println("Помилка типу: " + e.getMessage());
        }
        try {
            processor.processAll(List.of(), p -> true, OrderProcessor::applyDiscount);
        } catch (OrderProcessingException e) {
            System.out.println("Помилка: " + e.getMessage());
        }

        threadManager.shutdown();
        System.out.println("\nГотово.");
    }

    // чекаємо, поки всі потоки закінчать роботу
    private static void waitAll(List<Future<?>> futures) {
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                System.out.println("Помилка в потоці: " + e.getCause());
            }
        }
    }

    // щоб у консолі Windows українські літери не замінювалися на "?"
    private static void setupUtf8Console() {
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            try {
                new ProcessBuilder("cmd", "/c", "chcp 65001 >nul")
                        .redirectOutput(ProcessBuilder.Redirect.INHERIT)
                        .start().waitFor();
            } catch (Exception ignored) {
            }
        }
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
    }
}
