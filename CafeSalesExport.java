import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CafeSalesExport {

    static final String[] STORES = {"Indiranagar", "Koramangala", "Whitefield"};
    static final String[] PAYMENTS = {"UPI", "UPI", "UPI", "Card", "Cash"};

    static final String[][] DRINKS = {
        {"Filter Coffee", "60"}, {"Cappuccino", "140"}, {"Cold Coffee", "160"},
        {"Masala Chai", "50"}, {"Iced Tea", "120"}, {"Hot Chocolate", "170"}
    };
    static final String[][] PASTRIES = {
        {"Butter Croissant", "110"}, {"Choco Muffin", "95"}, {"Veg Puff", "45"},
        {"Brownie", "130"}, {"Cheese Sandwich", "150"}
    };

    public static void main(String[] args) {
        Random rnd = new Random(2026);
        List<Order> orders = new ArrayList<>();
        int id = 1001;

        LocalDate day = LocalDate.of(2026, 10, 1);
        LocalDate end = LocalDate.of(2026, 12, 10);

        while (!day.isAfter(end)) {
            boolean weekend = day.getDayOfWeek() == DayOfWeek.SATURDAY
                           || day.getDayOfWeek() == DayOfWeek.SUNDAY;
            int ordersToday = (weekend ? 7 : 4) + rnd.nextInt(4);

            for (int i = 0; i < ordersToday; i++) {
                String store = STORES[rnd.nextInt(STORES.length)];
                String pay = PAYMENTS[rnd.nextInt(PAYMENTS.length)];
                int qty = 1 + (rnd.nextInt(10) < 7 ? 0 : rnd.nextInt(3));
                String orderId = "CF-" + (id++);

                if (rnd.nextInt(100) < 62) {
                    String[] d = DRINKS[rnd.nextInt(DRINKS.length)];
                    boolean large = rnd.nextBoolean();
                    orders.add(new DrinkOrder(orderId, day, store, d[0],
                            Double.parseDouble(d[1]), qty, pay, large));
                } else {
                    String[] p = PASTRIES[rnd.nextInt(PASTRIES.length)];
                    boolean combo = qty >= 2 && rnd.nextInt(3) == 0;
                    orders.add(new PastryOrder(orderId, day, store, p[0],
                            Double.parseDouble(p[1]), qty, pay, combo));
                }
            }
            day = day.plusDays(1);
        }

        String file = "data/cafe_sales.csv";
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println("order_id,order_date,store,category,item,qty,unit_price,payment,total");
            for (Order o : orders) out.println(o.toCsv());
            System.out.println("Wrote " + orders.size() + " rows to " + file);
        } catch (IOException e) {
            System.err.println("Could not write file: " + e.getMessage());
        }
    }
}

abstract class Order {
    protected final String orderId, store, item, payment, category;
    protected final LocalDate date;
    protected final double unitPrice;
    protected final int qty;

    Order(String orderId, LocalDate date, String store, String category,
          String item, double unitPrice, int qty, String payment) {
        this.orderId = orderId; this.date = date; this.store = store;
        this.category = category; this.item = item;
        this.unitPrice = unitPrice; this.qty = qty; this.payment = payment;
    }

    abstract double total();

    String toCsv() {
        return String.format("%s,%s,%s,%s,%s,%d,%.2f,%s,%.2f",
                orderId, date, store, category, item, qty, unitPrice, payment, total());
    }
}

class DrinkOrder extends Order {
    private final boolean large;

    DrinkOrder(String id, LocalDate d, String store, String item,
               double price, int qty, String pay, boolean large) {
        super(id, d, store, "Beverage", item, price, qty, pay);
        this.large = large;
    }

    double total() {
        return unitPrice * qty + (large ? 30 * qty : 0);   // Rs 30 for large size
    }
}

class PastryOrder extends Order {
    private final boolean combo;

    PastryOrder(String id, LocalDate d, String store, String item,
                double price, int qty, String pay, boolean combo) {
        super(id, d, store, "Bakery", item, price, qty, pay);
        this.combo = combo;
    }

    double total() {
        double t = unitPrice * qty;
        return combo ? t * 0.90 : t;                        // 10% combo discount
    }
}
