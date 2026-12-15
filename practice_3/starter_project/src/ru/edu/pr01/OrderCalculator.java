package ru.edu.pr01;

import java.util.Locale;
import java.util.Scanner;

public class OrderCalculator {
    public static final int MIN_QTY = 1;
    public static final int MAX_QTY = 10_000;
    public static final double MIN_PRICE = 0.01;
    public static final double MAX_PRICE = 5_000_000.0;
    public static final double MIN_DISC = 0.0;
    public static final double MAX_DISC = 30.0;
    public static final double VAT_PERCENT = 20.0;

    // Зачётная книжка 25T1069: 69 % 8 + 1 = 6 -> порог бесплатной обработки = 35 000 руб.
    public static final double FREE_PROCESSING_LIMIT = 35_000.0;
    public static final double PROCESSING_FEE = 500.0;

    public static boolean isOrderValid(int qty, double price, double discount) {
        return qty >= MIN_QTY && qty <= MAX_QTY
                && price >= MIN_PRICE && price <= MAX_PRICE
                && discount >= MIN_DISC && discount <= MAX_DISC;
    }

    public static double calcBaseSum(int qty, double price) {
        return qty * price;
    }

    public static double calcDiscountSum(double baseSum, double discountPercent) {
        return baseSum * (discountPercent / 100.0);
    }

    public static double calcVatSum(double discountedSum) {
        return discountedSum * (VAT_PERCENT / 100.0);
    }

    public static double calcProcessingFee(double discountedSum) {
        return discountedSum >= FREE_PROCESSING_LIMIT ? 0.0 : PROCESSING_FEE;
    }

    public static double calcFinalTotal(int qty, double price, double discountPercent) {
        if (!isOrderValid(qty, price, discountPercent)) {
            throw new IllegalArgumentException("Параметры заказа вне допустимых границ");
        }
        double base = calcBaseSum(qty, price);
        double afterDisc = base - calcDiscountSum(base, discountPercent);
        return afterDisc + calcVatSum(afterDisc);
    }

    public static double calcFinalTotalWithProcessing(int qty, double price, double discountPercent) {
        if (!isOrderValid(qty, price, discountPercent)) {
            throw new IllegalArgumentException("Параметры заказа вне допустимых границ");
        }
        double base = calcBaseSum(qty, price);
        double afterDisc = base - calcDiscountSum(base, discountPercent);
        return afterDisc + calcVatSum(afterDisc) + calcProcessingFee(afterDisc);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        sc.useLocale(Locale.US);
        System.out.println("=== Расчёт заказа (порог обработки 35 000 руб.) ===");
        if (!sc.hasNextInt()) {
            System.out.println("Ошибка: количество должно быть целым.");
            return;
        }
        int qty = sc.nextInt();
        if (!sc.hasNextDouble()) {
            System.out.println("Ошибка: цена должна быть числом.");
            return;
        }
        double price = sc.nextDouble();
        if (!sc.hasNextDouble()) {
            System.out.println("Ошибка: скидка должна быть числом.");
            return;
        }
        double disc = sc.nextDouble();
        if (!isOrderValid(qty, price, disc)) {
            System.out.println("Ошибка: значения выходят за допустимые границы.");
            return;
        }
        double base = calcBaseSum(qty, price);
        double discSum = calcDiscountSum(base, disc);
        double afterDisc = base - discSum;
        double vat = calcVatSum(afterDisc);
        double fee = calcProcessingFee(afterDisc);
        System.out.printf(Locale.US, "База: %.2f руб.%nСкидка: %.2f руб.%nНДС: %.2f руб.%nОбработка: %.2f руб.%nИтого: %.2f руб.%n",
                base, discSum, vat, fee, afterDisc + vat + fee);
    }
}
