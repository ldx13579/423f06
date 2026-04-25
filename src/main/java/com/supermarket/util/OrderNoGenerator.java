package com.supermarket.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderNoGenerator {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final AtomicInteger PURCHASE_COUNTER = new AtomicInteger(1);
    private static final AtomicInteger SALE_COUNTER = new AtomicInteger(1);
    private static final int MAX_COUNTER = 9999;

    public static String generatePurchaseOrderNo() {
        String timestamp = LocalDateTime.now().format(DATE_FORMAT);
        int counter = PURCHASE_COUNTER.getAndIncrement();
        if (counter > MAX_COUNTER) {
            PURCHASE_COUNTER.set(1);
            counter = 1;
        }
        return String.format("PO%s%04d", timestamp, counter);
    }

    public static String generateSaleOrderNo() {
        String timestamp = LocalDateTime.now().format(DATE_FORMAT);
        int counter = SALE_COUNTER.getAndIncrement();
        if (counter > MAX_COUNTER) {
            SALE_COUNTER.set(1);
            counter = 1;
        }
        return String.format("SO%s%04d", timestamp, counter);
    }
}
