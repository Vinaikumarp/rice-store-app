-- Reference schema (the app creates the same tables automatically with ddl-auto=update).
-- Use this if you prefer to create tables yourself: mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS ricestore CHARACTER SET utf8mb4;
USE ricestore;

CREATE TABLE IF NOT EXISTS users (
    email          VARCHAR(255) NOT NULL PRIMARY KEY,
    name           VARCHAR(255) NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    created_at     DATETIME(6)  NOT NULL
);

CREATE TABLE IF NOT EXISTS rice_bags (
    id           VARCHAR(64)   NOT NULL PRIMARY KEY,
    name         VARCHAR(255)  NOT NULL,
    description  VARCHAR(500),
    weight_kg    INT           NOT NULL,
    price        DECIMAL(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
    id                VARCHAR(36)   NOT NULL PRIMARY KEY,
    user_email        VARCHAR(255)  NOT NULL,
    created_at        DATETIME(6)   NOT NULL,
    status            VARCHAR(20)   NOT NULL,
    shipping_address  VARCHAR(1000) NOT NULL,
    transaction_id    VARCHAR(64),
    total             DECIMAL(12,2) NOT NULL,
    INDEX idx_orders_user (user_email, created_at),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_email) REFERENCES users(email)
);

CREATE TABLE IF NOT EXISTS order_items (
    id            BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id      VARCHAR(36)   NOT NULL,
    rice_bag_id   VARCHAR(64)   NOT NULL,
    name          VARCHAR(255)  NOT NULL,
    weight_kg     INT           NOT NULL,
    unit_price    DECIMAL(10,2) NOT NULL,
    quantity      INT           NOT NULL,
    CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);
