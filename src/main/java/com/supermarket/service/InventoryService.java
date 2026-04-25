package com.supermarket.service;

import com.supermarket.entity.Product;

import java.util.List;

public class InventoryService {
    private ProductService productService = new ProductService();
    private static final int DEFAULT_EXPIRATION_WARNING_DAYS = 7;

    public List<Product> checkLowStock() {
        List<Product> lowStockProducts = productService.getLowStockProducts();
        return lowStockProducts;
    }

    public List<Product> checkExpiringSoon() {
        return checkExpiringSoon(DEFAULT_EXPIRATION_WARNING_DAYS);
    }

    public List<Product> checkExpiringSoon(int warningDays) {
        List<Product> expiringProducts = productService.getExpiringSoonProducts(warningDays);
        return expiringProducts;
    }

    public void displayInventoryAlerts() {
        List<Product> lowStockProducts = checkLowStock();
        List<Product> expiringProducts = checkExpiringSoon();
        
        boolean hasAlerts = !lowStockProducts.isEmpty() || !expiringProducts.isEmpty();
        
        if (hasAlerts) {
            System.out.println("\n===============================================");
            System.out.println("              库存预警提醒");
            System.out.println("===============================================");
            
            if (!lowStockProducts.isEmpty()) {
                System.out.println("\n【库存不足警告】");
                System.out.println("-----------------------------------------------");
                System.out.printf("%-10s %-15s %-8s %-8s\n", 
                    "条码", "商品名称", "当前库存", "最低库存");
                System.out.println("-----------------------------------------------");
                for (Product product : lowStockProducts) {
                    System.out.printf("%-10s %-15s %-8d %-8d\n",
                        product.getBarcode(),
                        truncate(product.getName(), 15),
                        product.getStock(),
                        product.getMinStock());
                }
            }
            
            if (!expiringProducts.isEmpty()) {
                System.out.println("\n【保质期临近警告】");
                System.out.println("-----------------------------------------------");
                System.out.printf("%-10s %-15s %-12s %-10s\n", 
                    "条码", "商品名称", "保质期", "剩余天数");
                System.out.println("-----------------------------------------------");
                for (Product product : expiringProducts) {
                    long daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(
                        java.time.LocalDate.now(), product.getExpirationDate());
                    System.out.printf("%-10s %-15s %-12s %-10d天\n",
                        product.getBarcode(),
                        truncate(product.getName(), 15),
                        product.getExpirationDate().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        daysRemaining);
                }
            }
            
            System.out.println("\n===============================================\n");
        }
    }

    private String truncate(String str, int maxLength) {
        if (str == null) {
            return "";
        }
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}
