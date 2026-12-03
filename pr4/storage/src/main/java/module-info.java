// Модуль зберігання замовлень
module shop.storage {
    // transitive: хто підключає shop.storage, автоматично бачить і shop.products
    requires transitive shop.products;

    exports com.shop.storage;
    // пакет com.shop.storage.internal НЕ експортується: інші модулі не мають до нього доступу
}
