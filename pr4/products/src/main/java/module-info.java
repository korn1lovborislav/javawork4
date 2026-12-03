// Модуль товарів: спільні класи, які потрібні всім іншим модулям
module shop.products {
    requires static lombok;          // Lombok потрібен лише під час компіляції

    exports com.shop.products;       // пакет відкритий для інших модулів
}
