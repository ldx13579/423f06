package com.supermarket.ui;

import com.supermarket.service.InventoryService;

import java.util.InputMismatchException;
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
            int choice = getMenuChoice("请选择操作：", 0, 6);
            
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
        return getIntInput(prompt, null, null);
    }

    public static int getIntInput(String prompt, Integer minValue, Integer maxValue) {
        while (true) {
            try {
                System.out.print(prompt);
                if (!scanner.hasNextLine()) {
                    System.out.println("输入无效，请重新输入！");
                    continue;
                }
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    return -1;
                }
                int value = Integer.parseInt(input);
                
                if (minValue != null && value < minValue) {
                    System.out.println("输入值不能小于 " + minValue + "，请重新输入！");
                    continue;
                }
                
                if (maxValue != null && value > maxValue) {
                    System.out.println("输入值不能大于 " + maxValue + "，请重新输入！");
                    continue;
                }
                
                return value;
            } catch (NumberFormatException e) {
                System.out.println("输入无效，请输入有效的整数！");
            } catch (InputMismatchException e) {
                System.out.println("输入格式错误，请重新输入！");
                scanner.nextLine();
            }
        }
    }

    public static int getMenuChoice(String prompt, int minChoice, int maxChoice) {
        while (true) {
            int choice = getIntInput(prompt);
            if (choice >= minChoice && choice <= maxChoice) {
                return choice;
            }
            System.out.println("无效的选择，请输入 " + minChoice + " 到 " + maxChoice + " 之间的数字！");
        }
    }

    public static String getStringInput(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        String input = scanner.nextLine().trim();
        return input == null ? "" : input;
    }

    public static String getNonEmptyStringInput(String prompt) {
        while (true) {
            String input = getStringInput(prompt);
            if (input.isEmpty()) {
                System.out.println("输入不能为空，请重新输入！");
                continue;
            }
            return input;
        }
    }

    public static double getDoubleInput(String prompt) {
        return getDoubleInput(prompt, null, null);
    }

    public static double getDoubleInput(String prompt, Double minValue, Double maxValue) {
        while (true) {
            try {
                System.out.print(prompt);
                if (!scanner.hasNextLine()) {
                    System.out.println("输入无效，请重新输入！");
                    continue;
                }
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    return 0.0;
                }
                double value = Double.parseDouble(input);
                
                if (minValue != null && value < minValue) {
                    System.out.println("输入值不能小于 " + minValue + "，请重新输入！");
                    continue;
                }
                
                if (maxValue != null && value > maxValue) {
                    System.out.println("输入值不能大于 " + maxValue + "，请重新输入！");
                    continue;
                }
                
                return value;
            } catch (NumberFormatException e) {
                System.out.println("输入无效，请输入有效的数字！");
            } catch (InputMismatchException e) {
                System.out.println("输入格式错误，请重新输入！");
                scanner.nextLine();
            }
        }
    }

    public static boolean confirm(String prompt) {
        while (true) {
            String input = getStringInput(prompt + " (y/n)：");
            if (input.equalsIgnoreCase("y") || input.equalsIgnoreCase("yes")) {
                return true;
            } else if (input.equalsIgnoreCase("n") || input.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("输入无效，请输入 y 或 n！");
        }
    }

    public static void waitForEnter() {
        System.out.print("\n按回车键继续...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }
}
