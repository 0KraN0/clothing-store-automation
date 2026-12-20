import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Интерфейс расчёта итоговой стоимости товара с учётом скидок.
 */
interface Discountable {
    double calculateFinalPrice(double loyaltyDiscount);
    double getSeasonalDiscount();
}

/**
 * Абстрактный базовый класс позиции товара в магазине одежды.
 * Демонстрирует инкапсуляцию, наследование и полиморфизм.
 */
abstract class ClothingItem implements Discountable {
    private final String sku;
    private final String title;
    private final String size;
    private final String color;
    private final double basePrice;
    private int stockQuantity;

    protected ClothingItem(String sku, String title, String size, String color, double basePrice, int stockQuantity) {
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Базовая цена должна быть положительной.");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Остаток на складе не может быть отрицательным.");
        }
        this.sku = sku;
        this.title = title;
        this.size = size;
        this.color = color;
        this.basePrice = basePrice;
        this.stockQuantity = stockQuantity;
    }

    public abstract String getCategoryName();

    @Override
    public double calculateFinalPrice(double loyaltyDiscount) {
        double afterSeasonal = basePrice * (1.0 - getSeasonalDiscount() / 100.0);
        double finalPrice = afterSeasonal * (1.0 - loyaltyDiscount / 100.0);
        return Math.round(finalPrice * 100.0) / 100.0;
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0 || quantity > stockQuantity) {
            throw new IllegalStateException("Недостаточно товара на складе для списания: " + sku);
        }
        this.stockQuantity -= quantity;
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество возврата должно быть больше нуля.");
        }
        this.stockQuantity += quantity;
    }

    public String getSku() { return sku; }
    public String getTitle() { return title; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public double getBasePrice() { return basePrice; }
    public int getStockQuantity() { return stockQuantity; }
}

/**
 * Верхняя одежда (действует сезонная скидка 15%).
 */
class Outerwear extends ClothingItem {
    private static final double SEASONAL_DISCOUNT = 15.0;

    public Outerwear(String sku, String title, String size, String color, double basePrice, int stockQuantity) {
        super(sku, title, size, color, basePrice, stockQuantity);
    }

    @Override
    public String getCategoryName() {
        return "Outerwear";
    }

    @Override
    public double getSeasonalDiscount() {
        return SEASONAL_DISCOUNT;
    }
}

/**
 * Повседневная одежда (действует акционная скидка 5%).
 */
class CasualWear extends ClothingItem {
    private static final double SEASONAL_DISCOUNT = 5.0;

    public CasualWear(String sku, String title, String size, String color, double basePrice, int stockQuantity) {
        super(sku, title, size, color, basePrice, stockQuantity);
    }

    @Override
    public String getCategoryName() {
        return "CasualWear";
    }

    @Override
    public double getSeasonalDiscount() {
        return SEASONAL_DISCOUNT;
    }
}

/**
 * Аксессуары (сезонная скидка не применяется, действует только карта лояльности).
 */
class Accessory extends ClothingItem {
    public Accessory(String sku, String title, String size, String color, double basePrice, int stockQuantity) {
        super(sku, title, size, color, basePrice, stockQuantity);
    }

    @Override
    public String getCategoryName() {
        return "Accessories";
    }

    @Override
    public double getSeasonalDiscount() {
        return 0.0;
    }
}

/**
 * Сущность покупателя и его карты лояльности.
 */
class Customer {
    private final String customerId;
    private final String fullName;
    private final double loyaltyDiscount;

    public Customer(String customerId, String fullName, double loyaltyDiscount) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.loyaltyDiscount = loyaltyDiscount;
    }

    public String getCustomerId() { return customerId; }
    public String getFullName() { return fullName; }
    public double getLoyaltyDiscount() { return loyaltyDiscount; }
}

/**
 * Позиция в кассовом чеке.
 */
class SaleItem {
    private final String sku;
    private final String title;
    private final String size;
    private final String color;
    private int quantity;
    private final double unitPrice;

    public SaleItem(String sku, String title, String size, String color, int quantity, double unitPrice) {
        this.sku = sku;
        this.title = title;
        this.size = size;
        this.color = color;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getSku() { return sku; }
    public String getTitle() { return title; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }

    public void reduceQuantity(int returnedQty) {
        this.quantity -= returnedQty;
    }
}

/**
 * Кассовый чек.
 */
class Sale {
    private final String saleId;
    private final Customer customer;
    private final String timestamp;
    private final List<SaleItem> items;
    private double totalAmount;
    private String status;

    public Sale(String saleId, Customer customer, List<SaleItem> items, double totalAmount) {
        this.saleId = saleId;
        this.customer = customer;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = "COMPLETED";
    }

    public String getSaleId() { return saleId; }
    public Customer getCustomer() { return customer; }
    public String getTimestamp() { return timestamp; }
    public List<SaleItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }

    public void applyRefund(double refundAmount) {
        this.totalAmount = Math.round((this.totalAmount - refundAmount) * 100.0) / 100.0;
        int remaining = 0;
        for (SaleItem item : items) {
            remaining += item.getQuantity();
        }
        this.status = (remaining == 0) ? "RETURNED" : "PARTIAL_RETURN";
    }
}

/**
 * Запрос позиции в корзину покупателя.
 */
class CartRequest {
    private final String sku;
    private final String size;
    private final String color;
    private final int quantity;

    public CartRequest(String sku, String size, String color, int quantity) {
        this.sku = sku;
        this.size = size;
        this.color = color;
        this.quantity = quantity;
    }

    public String getSku() { return sku; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public int getQuantity() { return quantity; }
}

/**
 * Сервисный класс управления складом и кассовыми операциями магазина.
 */
class StoreService {
    private final List<ClothingItem> catalog = new ArrayList<>();
    private final Map<String, Customer> customers = new HashMap<>();
    private final List<Sale> sales = new ArrayList<>();

    public void addProduct(ClothingItem item) {
        catalog.add(item);
    }

    public void registerCustomer(Customer customer) {
        customers.put(customer.getCustomerId(), customer);
    }

    public List<ClothingItem> searchItems(String category, String size, String color, boolean onlyInStock) {
        List<ClothingItem> result = new ArrayList<>();
        for (ClothingItem item : catalog) {
            if (onlyInStock && item.getStockQuantity() <= 0) {
                continue;
            }
            if (category != null && !item.getCategoryName().equalsIgnoreCase(category)) {
                continue;
            }
            if (size != null && !item.getSize().equalsIgnoreCase(size)) {
                continue;
            }
            if (color != null && !item.getColor().equalsIgnoreCase(color)) {
                continue;
            }
            result.add(item);
        }
        return result;
    }

    private ClothingItem findVariant(String sku, String size, String color) {
        for (ClothingItem item : catalog) {
            if (item.getSku().equals(sku)
                    && item.getSize().equals(size)
                    && item.getColor().equalsIgnoreCase(color)) {
                return item;
            }
        }
        return null;
    }

    public Sale createSale(String customerId, List<CartRequest> cart) {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Ошибка: клиент " + customerId + " не найден.");
        }
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Ошибка: корзина пуста.");
        }

        List<ClothingItem> matchedVariants = new ArrayList<>();
        List<SaleItem> saleItems = new ArrayList<>();
        double totalAmount = 0.0;

        for (CartRequest req : cart) {
            if (req.getQuantity() <= 0) {
                throw new IllegalArgumentException("Ошибка: некорректное количество для " + req.getSku());
            }
            ClothingItem variant = findVariant(req.getSku(), req.getSize(), req.getColor());
            if (variant == null) {
                throw new IllegalArgumentException(
                        "Ошибка: товар " + req.getSku() + " (" + req.getSize() + ", " + req.getColor() + ") не найден.");
            }
            if (variant.getStockQuantity() < req.getQuantity()) {
                throw new IllegalStateException(
                        "Ошибка: недостаточно товара '" + variant.getTitle() + "' (" + variant.getSize() + "). "
                                + "Запрошено: " + req.getQuantity() + ", в наличии: " + variant.getStockQuantity() + ".");
            }

            double unitPrice = variant.calculateFinalPrice(customer.getLoyaltyDiscount());
            double subtotal = Math.round(unitPrice * req.getQuantity() * 100.0) / 100.0;
            totalAmount = Math.round((totalAmount + subtotal) * 100.0) / 100.0;

            matchedVariants.add(variant);
            saleItems.add(new SaleItem(
                    variant.getSku(),
                    variant.getTitle(),
                    variant.getSize(),
                    variant.getColor(),
                    req.getQuantity(),
                    unitPrice
            ));
        }

        for (int i = 0; i < matchedVariants.size(); i++) {
            matchedVariants.get(i).decreaseStock(cart.get(i).getQuantity());
        }

        String saleId = String.format("CHK-%03d", sales.size() + 1);
        Sale sale = new Sale(saleId, customer, saleItems, totalAmount);
        sales.add(sale);
        return sale;
    }

    public double processReturn(String saleId, String sku, String size, String color, int returnQty) {
        if (returnQty <= 0) {
            throw new IllegalArgumentException("Ошибка: количество для возврата должно быть больше нуля.");
        }

        Sale targetSale = null;
        for (Sale sale : sales) {
            if (sale.getSaleId().equals(saleId)) {
                targetSale = sale;
                break;
            }
        }
        if (targetSale == null) {
            throw new IllegalArgumentException("Ошибка: чек с номером " + saleId + " не найден.");
        }

        for (SaleItem item : targetSale.getItems()) {
            if (item.getSku().equals(sku)
                    && item.getSize().equals(size)
                    && item.getColor().equalsIgnoreCase(color)) {
                if (item.getQuantity() < returnQty) {
                    throw new IllegalStateException(
                            "Ошибка: в чеке " + saleId + " числится только " + item.getQuantity() + " шт. товара " + sku);
                }

                double refundAmount = Math.round(item.getUnitPrice() * returnQty * 100.0) / 100.0;
                item.reduceQuantity(returnQty);
                targetSale.applyRefund(refundAmount);

                ClothingItem variant = findVariant(sku, size, color);
                if (variant != null) {
                    variant.increaseStock(returnQty);
                }
                return refundAmount;
            }
        }
        throw new IllegalArgumentException("Ошибка: позиция " + sku + " отсутствует в чеке " + saleId);
    }

    public void printShiftReport(int lowStockThreshold) {
        int activeReceipts = 0;
        int totalSoldUnits = 0;
        double totalRevenue = 0.0;

        for (Sale sale : sales) {
            if (!"RETURNED".equals(sale.getStatus())) {
                activeReceipts++;
                totalRevenue = Math.round((totalRevenue + sale.getTotalAmount()) * 100.0) / 100.0;
                for (SaleItem item : sale.getItems()) {
                    totalSoldUnits += item.getQuantity();
                }
            }
        }

        System.out.println("  Активных чеков: " + activeReceipts);
        System.out.println("  Продано единиц товара: " + totalSoldUnits + " шт.");
        System.out.printf(Locale.US, "  Выручка за смену: %.2f руб.%n", totalRevenue);
        System.out.println("  Позиции с низким остатком (требуется пополнение со склада):");
        for (ClothingItem item : catalog) {
            if (item.getStockQuantity() < lowStockThreshold) {
                System.out.printf("    ! %s (%s, размер %s, %s): %d шт.%n",
                        item.getSku(), item.getTitle(), item.getSize(), item.getColor(), item.getStockQuantity());
            }
        }
    }
}

/**
 * Точка входа для демонстрации работы объектно-ориентированной модели.
 */
public class ClothingStoreApp {
    public static void main(String[] args) {
        StoreService store = new StoreService();

        store.addProduct(new Outerwear("OUT-101", "Зимняя парка с капюшоном", "L", "Черный", 12000.0, 4));
        store.addProduct(new Outerwear("OUT-101", "Зимняя парка с капюшоном", "M", "Темно-синий", 12000.0, 2));
        store.addProduct(new Outerwear("OUT-102", "Демисезонное пальто", "M", "Бежевый", 9500.0, 1));
        store.addProduct(new CasualWear("CAS-201", "Джинсы прямого кроя", "32", "Синий", 4500.0, 6));
        store.addProduct(new CasualWear("CAS-202", "Хлопковый свитшот", "L", "Серый", 3200.0, 5));
        store.addProduct(new CasualWear("CAS-203", "Базовая футболка", "M", "Белый", 1500.0, 0));
        store.addProduct(new Accessory("ACC-301", "Кожаный ремень", "ONE_SIZE", "Черный", 2500.0, 8));
        store.addProduct(new Accessory("ACC-302", "Шерстяной шарф", "ONE_SIZE", "Бордовый", 1800.0, 2));

        store.registerCustomer(new Customer("CUST-01", "Иванова Мария Сергеевна", 10.0));
        store.registerCustomer(new Customer("CUST-02", "Петров Дмитрий Андреевич", 5.0));
        store.registerCustomer(new Customer("CUST-03", "Розничный покупатель (без карты)", 0.0));

        System.out.println("=== СИСТЕМА АВТОМАТИЗАЦИИ МАГАЗИНА ОДЕЖДЫ (JAVA / ООП-ПОДХОД) ===\n");

        System.out.println("[Тест 1] Поиск верхней одежды (Outerwear) размера L в наличии:");
        List<ClothingItem> found = store.searchItems("Outerwear", "L", null, true);
        for (ClothingItem item : found) {
            System.out.printf(Locale.US, "  - %s: %s (%s), цена: %.2f руб., остаток: %d шт.%n",
                    item.getSku(), item.getTitle(), item.getColor(), item.getBasePrice(), item.getStockQuantity());
        }

        System.out.println("\n[Тест 2] Оформление продажи для клиента CUST-01 (скидка 10%) — парка OUT-101 (L) и ремень ACC-301:");
        List<CartRequest> cart1 = new ArrayList<>();
        cart1.add(new CartRequest("OUT-101", "L", "Черный", 1));
        cart1.add(new CartRequest("ACC-301", "ONE_SIZE", "Черный", 1));
        Sale sale1 = store.createSale("CUST-01", cart1);
        System.out.printf(Locale.US, "  Успех! Сформирован чек %s на сумму %.2f руб.%n",
                sale1.getSaleId(), sale1.getTotalAmount());
        for (SaleItem line : sale1.getItems()) {
            System.out.printf(Locale.US, "    * %s (%s) x%d по %.2f руб.%n",
                    line.getTitle(), line.getSize(), line.getQuantity(), line.getUnitPrice());
        }

        System.out.println("\n[Тест 3] Попытка купить товар с нулевым остатком (футболка CAS-203, размер M):");
        try {
            List<CartRequest> cart2 = new ArrayList<>();
            cart2.add(new CartRequest("CAS-203", "M", "Белый", 1));
            store.createSale("CUST-02", cart2);
        } catch (RuntimeException ex) {
            System.out.println("  Результат: " + ex.getMessage());
        }

        System.out.println("\n[Тест 4] Оформление частичного возврата (ремень ACC-301 из чека CHK-001):");
        double refund = store.processReturn("CHK-001", "ACC-301", "ONE_SIZE", "Черный", 1);
        System.out.printf(Locale.US, "  Успех! Возврат по чеку CHK-001: 1 шт. (ACC-301), сумма к возврату: %.2f руб.%n", refund);

        System.out.println("\n[Тест 5] Попытка оформить возврат по несуществующему чеку CHK-999:");
        try {
            store.processReturn("CHK-999", "OUT-101", "L", "Черный", 1);
        } catch (RuntimeException ex) {
            System.out.println("  Результат: " + ex.getMessage());
        }

        System.out.println("\n[Тест 6] Итоговая сводка за смену и контроль остатков (< 3 шт.):");
        store.printShiftReport(3);
    }
}
