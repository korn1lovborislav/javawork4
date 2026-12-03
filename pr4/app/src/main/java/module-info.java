// Головний модуль програми: лише використовує інші модулі, сам нічого не експортує
module shop.app {
    requires shop.storage;      // разом з ним транзитивно приходить shop.products
    requires shop.processing;   // разом з ним приходять shop.products і shop.threads
    requires javafaker;         // бібліотека JavaFaker (автоматичний модуль)
    requires java.sql;          // потрібен бібліотеці SnakeYAML, яку використовує JavaFaker
}
