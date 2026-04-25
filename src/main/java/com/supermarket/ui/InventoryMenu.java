package com.supermarket.ui;

import com.supermarket.entity.Product;
import com.supermarket.service.InventoryService;
import com.supermarket.service.ProductService;
import com.supermarket.util.DateUtil;

import java.util.List;

public class InventoryMenu {
    private InventoryService inventoryService = new InventoryService();
    private ProductService productService = new ProductService();

    public void show() {
        while (true) {
            showMenu();
            int choice = Main.getIntInput("请选择操作：");
            
            switch (choice) {
                case 1:
                    checkLowStock();
                    break;
                case 2:
                    checkExpiringProducts();
                    break;
                case 3:
                    checkAllAlerts();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("无效的选择，请重新输入！");
            }
        }
    }

    private void showMenu() {
        System.out.println("\n===============================================");
        System.out.println("              库存预警管理");
        System.out.println("===============================================");
        System.out.println("1. 库存不足预警");
        System.out.println("2. 保质期临近预警");
        System.out.println("3. 查看所有预警");
        System.out.println("0. 返回主菜单");
        System.out.println("===============================================");
    }

    private void checkLowStock() {
        System.out.println("\n===============================================");
        System.out.println("              库存不足预警");
        System.out.println("===============================================");
        
        List<Product> lowStockProducts = inventoryService.checkLowStock();
        
        if (lowStockProducts.isEmpty()) {
            System.out.println("\n所有商品库存充足！");
        } else {
            System.out.println("\n发现 " + lowStockProducts.size() + " 种商品库存不足：");
            System.out.println("----------------------------------------------------------------------------------------");
            System.out.printf("%-6s %-12s %-15s %-10s %-8s %-8s\n",
                "ID", "条码", "商品名称", "分类", "当前库存", "最低库存");
            System.out.println("----------------------------------------------------------------------------------------");
            
            for (Product p : lowStockProducts) {
                System.out.printf("%-6d %-12s %-15s %-10s %-8d %-8d %s\n",
                    p.getId(),
                    p.getBarcode(),
                    truncate(p.getName(), 15),
                    truncate(p.getCategory(), 10),
                    p.getStock(),
                    p.getMinStock(),
                    p.getStock() == 0 ? "【缺货】" : "【不足】"
                );
            }
            System.out.println("----------------------------------------------------------------------------------------");
            System.out.println("\n建议：请及时补货！");
        }
        
        Main.waitForEnter();
    }

    private void checkExpiringProducts() {
        System.out.println("\n===============================================");
        System.out.println("              保质期临近预警");
        System.out.println("===============================================");
        
        int warningDays = Main.getIntInput("请输入预警天数（默认7天）：");
        if (warningDays <= 0) {
            warningDays = 7;
        }
        
        List<Product> expiringProducts = inventoryService.checkExpiringSoon(warningDays);
        
        if (expiringProducts.isEmpty()) {
            System.out.println("\n无临近保质期的商品！");
        } else {
            System.out.println("\n发现 " + expiringProducts.size() + " 种商品将在 " + warningDays + " 天内过期：");
            System.out.println("----------------------------------------------------------------------------------------");
            System.out.printf("%-6s %-12s %-15s %-10s %-8s %-12s %-10s\n",
                "ID", "条码", "商品名称", "分类", "库存", "保质期", "剩余天数");
            System.out.println("----------------------------------------------------------------------------------------");
            
            for (Product p : expiringProducts) {
                long daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(
                    java.time.LocalDate.now(), p.getExpirationDate());
                
                String status = "";
                if (daysRemaining <= 1) {
                    status = "【即将过期】";
                } else if (daysRemaining <= 3) {
                    status = "【紧急】";
                }
                
                System.out.printf("%-6d %-12s %-15s %-10s %-8d %-12s %-10d %s\n",
                    p.getId(),
                    p.getBarcode(),
                    truncate(p.getName(), 15),
                    truncate(p.getCategory(), 10),
                    p.getStock(),
                    DateUtil.formatDate(p.getExpirationDate()),
                    daysRemaining,
                    status
                );
            }
            System.out.println("----------------------------------------------------------------------------------------");
            System.out.println("\n建议：请尽快处理这些商品（促销、退货等）！");
        }
        
        Main.waitForEnter();
    }

    private void checkAllAlerts() {
        System.out.println("\n===============================================");
        System.out.println("              所有库存预警");
        System.out.println("===============================================");
        
        inventoryService.displayInventoryAlerts();
        
        Main.waitForEnter();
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
