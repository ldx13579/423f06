package com.supermarket.ui;

import com.supermarket.service.InventoryService;

import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final InventoryService inventoryService = new InventoryService();
    
    private static final ProductMenu productMenu = new ProductMenu();
    private static final SupplierMenu supplierMenu = new SupplierMenu();
    private static final PurchaseMenu purchaseMenu = new PurchaseMenu();
    private static final SaleMenu saleMenu = new SaleMenu();
    private static final InventoryMenu inventoryMenu = new InventoryMenu();

    public static void main(String[] args) {
        System.out.println("\n===============================================");
        System.out.println("         欢迎使用超市管理系统 v1.0");
        System.out.println("===============================================\n");
        
        inventoryService.displayInventoryAlerts();
        
        while (true) {
            showMainMenu();
            int choice = getIntInput("请选择操作：");
            
            switch (choice) {
                case 1:
                    productMenu.show();
                    break;
                case 2:
                    purchaseMenu.show();
                    break;
                case 3:
                    saleMenu.show();
                    break;
                case 4:
                    inventoryMenu.show();
                    break;
                case 5:
                    supplierMenu.show();
                    break;
                case 6:
                    inventoryService.displayInventoryAlerts();
                    break;
                case 0:
                    System.out.println("\n感谢使用超市管理系统，再见！");
                    scanner.close();
                    return;
                default:
                    System.out.println("无效的选择，请重新输入！");
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n===============================================");
        System.out.println("                 主菜单");
        System.out.println("===============================================");
        System.out.println("1. 商品信息管理");
        System.out.println("2. 采购入库管理");
        System.out.println("3. 销售收银管理");
        System.out.println("4. 库存预警管理");
        System.out.println("5. 供应商管理");
        System.out.println("6. 查看当前预警");
        System.out.println("0. 退出系统");
        System.out.println("===============================================");
    }

    public static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    return -1;
                }
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("输入无效，请输入数字！");
            }
        }
    }

    public static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    return 0.0;
                }
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("输入无效，请输入数字！");
            }
        }
    }

    public static void waitForEnter() {
        System.out.print("\n按回车键继续...");
        scanner.nextLine();
    }
}
