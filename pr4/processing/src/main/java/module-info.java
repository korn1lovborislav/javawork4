// Модуль обробки замовлень: використовує товари та пул потоків
module shop.processing {
    requires transitive shop.products;
    requires transitive shop.threads;

    exports com.shop.processing;
    // com.shop.processing.internal (перевірка цін) не експортується
}
