"""
Процедурная реализация автоматизации операций розничного магазина одежды в ТЦ.
Язык: Python 3 (строго процедурный стиль без классов, на базе dict и list).
"""

from datetime import datetime


def init_store_data():
    """Инициализация справочников категорий, каталога и клиентов."""
    seasonal_discounts = {
        "Outerwear": 15.0,
        "CasualWear": 5.0,
        "Accessories": 0.0,
    }

    catalog = [
        {
            "sku": "OUT-101",
            "title": "Зимняя парка с капюшоном",
            "category": "Outerwear",
            "size": "L",
            "color": "Черный",
            "base_price": 12000.0,
            "stock_qty": 4,
        },
        {
            "sku": "OUT-101",
            "title": "Зимняя парка с капюшоном",
            "category": "Outerwear",
            "size": "M",
            "color": "Темно-синий",
            "base_price": 12000.0,
            "stock_qty": 2,
        },
        {
            "sku": "OUT-102",
            "title": "Демисезонное пальто",
            "category": "Outerwear",
            "size": "M",
            "color": "Бежевый",
            "base_price": 9500.0,
            "stock_qty": 1,
        },
        {
            "sku": "CAS-201",
            "title": "Джинсы прямого кроя",
            "category": "CasualWear",
            "size": "32",
            "color": "Синий",
            "base_price": 4500.0,
            "stock_qty": 6,
        },
        {
            "sku": "CAS-202",
            "title": "Хлопковый свитшот",
            "category": "CasualWear",
            "size": "L",
            "color": "Серый",
            "base_price": 3200.0,
            "stock_qty": 5,
        },
        {
            "sku": "CAS-203",
            "title": "Базовая футболка",
            "category": "CasualWear",
            "size": "M",
            "color": "Белый",
            "base_price": 1500.0,
            "stock_qty": 0,
        },
        {
            "sku": "ACC-301",
            "title": "Кожаный ремень",
            "category": "Accessories",
            "size": "ONE_SIZE",
            "color": "Черный",
            "base_price": 2500.0,
            "stock_qty": 8,
        },
        {
            "sku": "ACC-302",
            "title": "Шерстяной шарф",
            "category": "Accessories",
            "size": "ONE_SIZE",
            "color": "Бордовый",
            "base_price": 1800.0,
            "stock_qty": 2,
        },
    ]

    customers = {
        "CUST-01": {"name": "Иванова Мария Сергеевна", "loyalty_discount": 10.0},
        "CUST-02": {"name": "Петров Дмитрий Андреевич", "loyalty_discount": 5.0},
        "CUST-03": {"name": "Розничный покупатель (без карты)", "loyalty_discount": 0.0},
    }

    sales = []
    return seasonal_discounts, catalog, customers, sales


def search_items(catalog, category=None, size=None, color=None, only_in_stock=True):
    """
    Алгоритм фильтрации каталога по заданным критериям.
    Вычислительная сложность: O(n), где n — количество позиций в каталоге.
    """
    results = []
    for item in catalog:
        if only_in_stock and item["stock_qty"] <= 0:
            continue
        if category and item["category"].lower() != category.lower():
            continue
        if size and item["size"].lower() != size.lower():
            continue
        if color and item["color"].lower() != color.lower():
            continue
        results.append(item)
    return results


def find_variant(catalog, sku, size, color):
    """Поиск конкретного варианта товара по артикулу, размеру и цвету. Сложность: O(n)."""
    for item in catalog:
        if (
            item["sku"] == sku
            and item["size"] == size
            and item["color"].lower() == color.lower()
        ):
            return item
    return None


def calculate_item_price(base_price, seasonal_discount, loyalty_discount):
    """
    Расчёт итоговой цены единицы товара с последовательным применением
    сезонной скидки категории и скидки по карте лояльности.
    Вычислительная сложность: O(1).
    """
    price_after_seasonal = base_price * (1.0 - seasonal_discount / 100.0)
    final_price = price_after_seasonal * (1.0 - loyalty_discount / 100.0)
    return round(final_price, 2)


def create_sale(catalog, customers, seasonal_discounts, sales, customer_id, cart):
    """
    Оформление продажи: валидация корзины и остатков, расчёт стоимости,
    списание товара со склада и регистрация чека.
    Вычислительная сложность: O(k * n), где k — число позиций в корзине, n — размер каталога.
    """
    if customer_id not in customers:
        return False, f"Ошибка: клиент {customer_id} не найден."
    if not cart:
        return False, "Ошибка: корзина пуста."

    loyalty_disc = customers[customer_id]["loyalty_discount"]
    prepared_items = []
    total_amount = 0.0

    for entry in cart:
        qty = entry.get("quantity", 0)
        if qty <= 0:
            return False, f"Ошибка: некорректное количество ({qty}) для {entry.get('sku')}."

        variant = find_variant(catalog, entry["sku"], entry["size"], entry["color"])
        if variant is None:
            return False, f"Ошибка: товар {entry['sku']} ({entry['size']}, {entry['color']}) не найден."
        if variant["stock_qty"] < qty:
            return False, (
                f"Ошибка: недостаточно товара '{variant['title']}' ({variant['size']}). "
                f"Запрошено: {qty}, в наличии: {variant['stock_qty']}."
            )

        seasonal_disc = seasonal_discounts.get(variant["category"], 0.0)
        unit_price = calculate_item_price(variant["base_price"], seasonal_disc, loyalty_disc)
        subtotal = round(unit_price * qty, 2)
        total_amount = round(total_amount + subtotal, 2)

        prepared_items.append(
            {
                "variant": variant,
                "sku": variant["sku"],
                "title": variant["title"],
                "size": variant["size"],
                "color": variant["color"],
                "quantity": qty,
                "unit_price": unit_price,
            }
        )

    for line in prepared_items:
        line["variant"]["stock_qty"] -= line["quantity"]

    sale_id = f"CHK-{len(sales) + 1:03d}"
    sale_record = {
        "sale_id": sale_id,
        "customer_id": customer_id,
        "customer_name": customers[customer_id]["name"],
        "date": datetime.now().strftime("%Y-%m-%d %H:%M"),
        "items": [
            {
                "sku": line["sku"],
                "title": line["title"],
                "size": line["size"],
                "color": line["color"],
                "quantity": line["quantity"],
                "unit_price": line["unit_price"],
            }
            for line in prepared_items
        ],
        "total_amount": total_amount,
        "status": "COMPLETED",
    }
    sales.append(sale_record)
    return True, sale_record


def process_return(catalog, sales, sale_id, sku, size, color, return_qty):
    """
    Оформление возврата позиции по номеру чека и возврат товара на склад.
    Вычислительная сложность: O(m + k + n), где m — число чеков, k — позиций в чеке.
    """
    if return_qty <= 0:
        return False, "Ошибка: количество для возврата должно быть больше нуля."

    target_sale = None
    for sale in sales:
        if sale["sale_id"] == sale_id:
            target_sale = sale
            break

    if target_sale is None:
        return False, f"Ошибка: чек с номером {sale_id} не найден."

    for item in target_sale["items"]:
        if (
            item["sku"] == sku
            and item["size"] == size
            and item["color"].lower() == color.lower()
        ):
            if item["quantity"] < return_qty:
                return False, (
                    f"Ошибка: в чеке {sale_id} числится только {item['quantity']} шт. "
                    f"товара {sku}, возврат {return_qty} шт. невозможен."
                )

            refund_amount = round(item["unit_price"] * return_qty, 2)
            item["quantity"] -= return_qty
            target_sale["total_amount"] = round(target_sale["total_amount"] - refund_amount, 2)

            variant = find_variant(catalog, sku, size, color)
            if variant is not None:
                variant["stock_qty"] += return_qty

            remaining_qty = sum(line["quantity"] for line in target_sale["items"])
            target_sale["status"] = "RETURNED" if remaining_qty == 0 else "PARTIAL_RETURN"

            return True, {
                "sale_id": sale_id,
                "sku": sku,
                "returned_qty": return_qty,
                "refund_amount": refund_amount,
                "new_status": target_sale["status"],
            }

    return False, f"Ошибка: позиция {sku} ({size}, {color}) отсутствует в чеке {sale_id}."


def get_shift_report(catalog, sales, low_stock_threshold=3):
    """
    Формирование сводки за смену: общая выручка, проданные единицы и список
    позиций с критически низким остатком.
    Вычислительная сложность: O(m * k + n).
    """
    total_revenue = 0.0
    total_sold_units = 0
    active_receipts = 0

    for sale in sales:
        if sale["status"] != "RETURNED":
            active_receipts += 1
            total_revenue = round(total_revenue + sale["total_amount"], 2)
            for item in sale["items"]:
                total_sold_units += item["quantity"]

    low_stock_items = [
        item for item in catalog if item["stock_qty"] < low_stock_threshold
    ]

    return {
        "active_receipts": active_receipts,
        "total_sold_units": total_sold_units,
        "total_revenue": total_revenue,
        "low_stock_items": low_stock_items,
    }


def run_demo():
    """Запуск демонстрационного набора из 6 тестовых сценариев."""
    seasonal_discounts, catalog, customers, sales = init_store_data()
    print("=== СИСТЕМА АВТОМАТИЗАЦИИ МАГАЗИНА ОДЕЖДЫ (PYTHON / ПРОЦЕДУРНЫЙ ПОДХОД) ===\n")

    print("[Тест 1] Поиск верхней одежды (Outerwear) размера L в наличии:")
    found = search_items(catalog, category="Outerwear", size="L", only_in_stock=True)
    for item in found:
        print(f"  - {item['sku']}: {item['title']} ({item['color']}), цена: {item['base_price']} руб., остаток: {item['stock_qty']} шт.")

    print("\n[Тест 2] Оформление продажи для клиента CUST-01 (скидка 10%) — парка OUT-101 (L) и ремень ACC-301:")
    ok, res = create_sale(
        catalog,
        customers,
        seasonal_discounts,
        sales,
        "CUST-01",
        [
            {"sku": "OUT-101", "size": "L", "color": "Черный", "quantity": 1},
            {"sku": "ACC-301", "size": "ONE_SIZE", "color": "Черный", "quantity": 1},
        ],
    )
    if ok:
        print(f"  Успех! Сформирован чек {res['sale_id']} на сумму {res['total_amount']} руб.")
        for line in res["items"]:
            print(f"    * {line['title']} ({line['size']}) x{line['quantity']} по {line['unit_price']} руб.")

    print("\n[Тест 3] Попытка купить товар с нулевым остатком (футболка CAS-203, размер M):")
    ok, res = create_sale(
        catalog,
        customers,
        seasonal_discounts,
        sales,
        "CUST-02",
        [{"sku": "CAS-203", "size": "M", "color": "Белый", "quantity": 1}],
    )
    print(f"  Результат: {res}")

    print("\n[Тест 4] Оформление частичного возврата (ремень ACC-301 из чека CHK-001):")
    ok, res = process_return(catalog, sales, "CHK-001", "ACC-301", "ONE_SIZE", "Черный", 1)
    if ok:
        print(
            f"  Успех! Возврат по чеку {res['sale_id']}: {res['returned_qty']} шт. ({res['sku']}), "
            f"сумма к возврату: {res['refund_amount']} руб., статус чека: {res['new_status']}"
        )

    print("\n[Тест 5] Попытка оформить возврат по несуществующему чеку CHK-999:")
    ok, res = process_return(catalog, sales, "CHK-999", "OUT-101", "L", "Черный", 1)
    print(f"  Результат: {res}")

    print("\n[Тест 6] Итоговая сводка за смену и контроль остатков (< 3 шт.):")
    report = get_shift_report(catalog, sales, low_stock_threshold=3)
    print(f"  Активных чеков: {report['active_receipts']}")
    print(f"  Продано единиц товара: {report['total_sold_units']} шт.")
    print(f"  Выручка за смену: {report['total_revenue']} руб.")
    print("  Позиции с низким остатком (требуется пополнение со склада):")
    for item in report["low_stock_items"]:
        print(f"    ! {item['sku']} ({item['title']}, размер {item['size']}, {item['color']}): {item['stock_qty']} шт.")


if __name__ == "__main__":
    run_demo()
