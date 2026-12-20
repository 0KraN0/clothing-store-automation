-- Физическая модель данных: Розничная торговля одеждой в торговом центре
-- СУБД: PostgreSQL 15+

DROP TABLE IF EXISTS sale_items CASCADE;
DROP TABLE IF EXISTS sales CASCADE;
DROP TABLE IF EXISTS product_variants CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS customers CASCADE;

CREATE TABLE categories (
    category_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    seasonal_discount NUMERIC(5, 2) NOT NULL DEFAULT 0.00 CHECK (seasonal_discount >= 0 AND seasonal_discount <= 100)
);

CREATE TABLE products (
    sku VARCHAR(20) PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    category_id INT NOT NULL REFERENCES categories(category_id) ON DELETE RESTRICT,
    base_price NUMERIC(10, 2) NOT NULL CHECK (base_price > 0)
);

CREATE TABLE product_variants (
    variant_id SERIAL PRIMARY KEY,
    sku VARCHAR(20) NOT NULL REFERENCES products(sku) ON DELETE CASCADE,
    size VARCHAR(10) NOT NULL,
    color VARCHAR(50) NOT NULL,
    stock_qty INT NOT NULL DEFAULT 0 CHECK (stock_qty >= 0),
    UNIQUE (sku, size, color)
);

CREATE TABLE customers (
    customer_id VARCHAR(20) PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    loyalty_discount NUMERIC(5, 2) NOT NULL DEFAULT 0.00 CHECK (loyalty_discount >= 0 AND loyalty_discount <= 50)
);

CREATE TABLE sales (
    sale_id VARCHAR(20) PRIMARY KEY,
    customer_id VARCHAR(20) REFERENCES customers(customer_id) ON DELETE SET NULL,
    sale_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (total_amount >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED' CHECK (status IN ('COMPLETED', 'PARTIAL_RETURN', 'RETURNED'))
);

CREATE TABLE sale_items (
    item_id SERIAL PRIMARY KEY,
    sale_id VARCHAR(20) NOT NULL REFERENCES sales(sale_id) ON DELETE CASCADE,
    variant_id INT NOT NULL REFERENCES product_variants(variant_id) ON DELETE RESTRICT,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL CHECK (unit_price >= 0)
);

CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_variants_sku_size ON product_variants(sku, size);
CREATE INDEX idx_sales_customer ON sales(customer_id);
CREATE INDEX idx_sale_items_sale ON sale_items(sale_id);

INSERT INTO categories (category_id, name, seasonal_discount) VALUES
    (1, 'Outerwear', 15.00),
    (2, 'CasualWear', 5.00),
    (3, 'Accessories', 0.00);

INSERT INTO products (sku, title, category_id, base_price) VALUES
    ('OUT-101', 'Зимняя парка с капюшоном', 1, 12000.00),
    ('OUT-102', 'Демисезонное пальто', 1, 9500.00),
    ('CAS-201', 'Джинсы прямого кроя', 2, 4500.00),
    ('CAS-202', 'Хлопковый свитшот', 2, 3200.00),
    ('CAS-203', 'Базовая футболка', 2, 1500.00),
    ('ACC-301', 'Кожаный ремень', 3, 2500.00),
    ('ACC-302', 'Шерстяной шарф', 3, 1800.00);

INSERT INTO product_variants (sku, size, color, stock_qty) VALUES
    ('OUT-101', 'L', 'Черный', 4),
    ('OUT-101', 'M', 'Темно-синий', 2),
    ('OUT-102', 'M', 'Бежевый', 1),
    ('CAS-201', '32', 'Синий', 6),
    ('CAS-202', 'L', 'Серый', 5),
    ('CAS-203', 'M', 'Белый', 0),
    ('ACC-301', 'ONE_SIZE', 'Черный', 8),
    ('ACC-302', 'ONE_SIZE', 'Бордовый', 2);

INSERT INTO customers (customer_id, full_name, phone, loyalty_discount) VALUES
    ('CUST-01', 'Иванова Мария Сергеевна', '+79161112233', 10.00),
    ('CUST-02', 'Петров Дмитрий Андреевич', '+79264445566', 5.00),
    ('CUST-03', 'Розничный покупатель (без карты)', '+70000000000', 0.00);

-- Запрос 1: Поиск товаров в наличии по категории и размеру
SELECT
    p.sku,
    p.title,
    c.name AS category,
    pv.size,
    pv.color,
    p.base_price,
    c.seasonal_discount,
    pv.stock_qty
FROM products p
JOIN categories c ON p.category_id = c.category_id
JOIN product_variants pv ON p.sku = pv.sku
WHERE c.name = 'Outerwear' AND pv.size = 'L' AND pv.stock_qty > 0;

-- Запрос 2: Контроль критически низких остатков (менее 3 единиц) для дозаказа
SELECT
    p.sku,
    p.title,
    pv.size,
    pv.color,
    pv.stock_qty
FROM product_variants pv
JOIN products p ON pv.sku = p.sku
WHERE pv.stock_qty < 3
ORDER BY pv.stock_qty ASC;

-- Запрос 3: Сводка выручки по завершённым продажам
SELECT
    COUNT(DISTINCT s.sale_id) AS total_receipts,
    COALESCE(SUM(si.quantity), 0) AS total_items_sold,
    COALESCE(SUM(s.total_amount), 0.00) AS total_revenue
FROM sales s
LEFT JOIN sale_items si ON s.sale_id = si.sale_id
WHERE s.status <> 'RETURNED';
