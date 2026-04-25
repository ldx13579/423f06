package com.supermarket.ui;

import com.supermarket.entity.Product;
import com.supermarket.service.ProductService;
import com.supermarket.util.DateUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProductMenu {
    private ProductService productService = new ProductService();

    public void show() {
        while (true) {
            showMenu();
            int choice = Main.getIntInput("请选择操作：");
            
            switch (choice) {
                case 1:
                    addProduct();
                    break;
                case 2:
                    updateProduct();
                    break;
                case 3:
                    deleteProduct();
                    break;
                case 4:
                    searchProduct();
                    break;
                case 5:
                    listAllProducts();
                    break;
                case 6:
                    listByCategory();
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
        System.out.println("              商品信息管理");
        System.out.println("===============================================");
        System.out.println("1. 添加商品");
        System.out.println("2. 修改商品");
        System.out.println("3. 删除商品");
        System.out.println("4. 搜索商品");
        System.out.println("5. 查看所有商品");
        System.out.println("6. 按分类查看");
        System.out.println("0. 返回主菜单");
        System.out.println("===============================================");
    }

    private void addProduct() {
        System.out.println("\n--- 添加商品 ---");
        
        String name = Main.getStringInput("请输入商品名称：");
        if (name.isEmpty()) {
            System.out.println("商品名称不能为空！");
            return;
        }
        
        String barcode = Main.getStringInput("请输入商品条码：");
        if (barcode.isEmpty()) {
            System.out.println("商品条码不能为空！");
            return;
        }
        
        String category = Main.getStringInput("请输入商品分类：");
        double purchasePrice = Main.getDoubleInput("请输入进价：");
        double salePrice = Main.getDoubleInput("请输入售价：");
        int stock = Main.getIntInput("请输入初始库存：");
        int minStock = Main.getIntInput("请输入最低库存预警线：");
        
        String expirationDateStr = Main.getStringInput("请输入保质期(yyyy-MM-dd，可不填)：");
        LocalDate expirationDate = null;
        if (!expirationDateStr.isEmpty()) {
            expirationDate = DateUtil.parseDate(expirationDateStr);
        }
        
        try {
            Product product = new Product(
                name, barcode, category,
                BigDecimal.valueOf(purchasePrice),
                BigDecimal.valueOf(salePrice),
                stock, minStock, expirationDate
            );
            productService.addProduct(product);
            System.out.println("商品添加成功！ID: " + product.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("添加失败：" + e.getMessage());
        }
        
        Main.waitForEnter();
    }

    private void updateProduct() {
        System.out.println("\n--- 修改商品 ---");
        
        String barcode = Main.getStringInput("请输入要修改的商品条码：");
        Product product = productService.getProductByBarcode(barcode);
        
        if (product == null) {
            System.out.println("未找到该商品！");
            Main.waitForEnter();
            return;
        }
        
        displayProduct(product);
        
        System.out.println("\n请输入新的信息（直接回车保留原值）：");
        
        String name = Main.getStringInput("商品名称(" + product.getName() + ")：");
        if (!name.isEmpty()) {
            product.setName(name);
        }
        
        String category = Main.getStringInput("商品分类(" + product.getCategory() + ")：");
        if (!category.isEmpty()) {
            product.setCategory(category);
        }
        
        String purchasePriceStr = Main.getStringInput("进价(" + product.getPurchasePrice() + ")：");
        if (!purchasePriceStr.isEmpty()) {
            try {
                product.setPurchasePrice(new BigDecimal(purchasePriceStr));
            } catch (NumberFormatException e) {
                System.out.println("价格格式无效，保留原值");
            }
        }
        
        String salePriceStr = Main.getStringInput("售价(" + product.getSalePrice() + ")：");
        if (!salePriceStr.isEmpty()) {
            try {
                product.setSalePrice(new BigDecimal(salePriceStr));
            } catch (NumberFormatException e) {
                System.out.println("价格格式无效，保留原值");
            }
        }
        
        String minStockStr = Main.getStringInput("最低库存预警线(" + product.getMinStock() + ")：");
        if (!minStockStr.isEmpty()) {
            try {
                product.setMinStock(Integer.parseInt(minStockStr));
            } catch (NumberFormatException e) {
                System.out.println("数量格式无效，保留原值");
            }
        }
        
        String expirationDateStr = Main.getStringInput("保质期(yyyy-MM-dd，当前：" + 
            (product.getExpirationDate() != null ? DateUtil.formatDate(product.getExpirationDate()) : "无") + ")：");
        if (!expirationDateStr.isEmpty()) {
            product.setExpirationDate(DateUtil.parseDate(expirationDateStr));
        }
        
        try {
            productService.updateProduct(product);
            System.out.println("商品修改成功！");
        } catch (IllegalArgumentException e) {
            System.out.println("修改失败：" + e.getMessage());
        }
        
        Main.waitForEnter();
    }

    private void deleteProduct() {
        System.out.println("\n--- 删除商品 ---");
        
        String barcode = Main.getStringInput("请输入要删除的商品条码：");
        Product product = productService.getProductByBarcode(barcode);
        
        if (product == null) {
            System.out.println("未找到该商品！");
            Main.waitForEnter();
            return;
        }
        
        displayProduct(product);
        
        String confirm = Main.getStringInput("确定要删除该商品吗？(y/n)：");
        if (confirm.equalsIgnoreCase("y")) {
            productService.deleteProduct(product.getId());
            System.out.println("商品删除成功！");
        } else {
            System.out.println("取消删除");
        }
        
        Main.waitForEnter();
    }

    private void searchProduct() {
        System.out.println("\n--- 搜索商品 ---");
        
        String keyword = Main.getStringInput("请输入商品名称或条码：");
        List<Product> products = productService.searchProducts(keyword);
        
        if (products.isEmpty()) {
            System.out.println("未找到匹配的商品！");
        } else {
            displayProductList(products);
        }
        
        Main.waitForEnter();
    }

    private void listAllProducts() {
        System.out.println("\n--- 所有商品列表 ---");
        
        List<Product> products = productService.getAllProducts();
        
        if (products.isEmpty()) {
            System.out.println("暂无商品信息！");
        } else {
            displayProductList(products);
        }
        
        Main.waitForEnter();
    }

    private void listByCategory() {
        System.out.println("\n--- 按分类查看商品 ---");
        
        String category = Main.getStringInput("请输入分类名称：");
        List<Product> products = productService.getProductsByCategory(category);
        
        if (products.isEmpty()) {
            System.out.println("该分类下暂无商品！");
        } else {
            System.out.println("\n分类：" + category);
            displayProductList(products);
        }
        
        Main.waitForEnter();
    }

    private void displayProductList(List<Product> products) {
        System.out.println("---------------------------------------------------------------------------------------------------");
        System.out.printf("%-6s %-12s %-15s %-10s %-8s %-8s %-8s %-12s\n",
            "ID", "条码", "名称", "分类", "进价", "售价", "库存", "保质期");
        System.out.println("---------------------------------------------------------------------------------------------------");
        
        for (Product p : products) {
            System.out.printf("%-6d %-12s %-15s %-10s %-8.2f %-8.2f %-8d %-12s\n",
                p.getId(),
                p.getBarcode(),
                truncate(p.getName(), 15),
                truncate(p.getCategory(), 10),
                p.getPurchasePrice(),
                p.getSalePrice(),
                p.getStock(),
                p.getExpirationDate() != null ? DateUtil.formatDate(p.getExpirationDate()) : "无"
            );
        }
        System.out.println("---------------------------------------------------------------------------------------------------");
    }

    private void displayProduct(Product product) {
        System.out.println("\n商品信息：");
        System.out.println("---------------------------------------");
        System.out.println("ID: " + product.getId());
        System.out.println("条码: " + product.getBarcode());
        System.out.println("名称: " + product.getName());
        System.out.println("分类: " + product.getCategory());
        System.out.println("进价: ￥" + product.getPurchasePrice());
        System.out.println("售价: ￥" + product.getSalePrice());
        System.out.println("库存: " + product.getStock() + " 件");
        System.out.println("最低库存: " + product.getMinStock() + " 件");
        System.out.println("保质期: " + (product.getExpirationDate() != null ? 
            DateUtil.formatDate(product.getExpirationDate()) : "无"));
        System.out.println("---------------------------------------");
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
