package com.supermarket.ui;

import com.supermarket.entity.Product;
import com.supermarket.entity.SaleItem;
import com.supermarket.entity.SaleOrder;
import com.supermarket.service.ProductService;
import com.supermarket.service.SaleService;
import com.supermarket.util.DateUtil;

import java.math.BigDecimal;
import java.util.List;

public class SaleMenu {
    private SaleService saleService = new SaleService();
    private ProductService productService = new ProductService();

    public void show() {
        while (true) {
            showMenu();
            int choice = Main.getIntInput("请选择操作：");
            
            switch (choice) {
                case 1:
                    startSale();
                    break;
                case 2:
                    viewSaleOrder();
                    break;
                case 3:
                    listSaleOrders();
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
        System.out.println("              销售收银管理");
        System.out.println("===============================================");
        System.out.println("1. 开始收银");
        System.out.println("2. 查看销售单详情");
        System.out.println("3. 查看所有销售单");
        System.out.println("0. 返回主菜单");
        System.out.println("===============================================");
    }

    private void startSale() {
        System.out.println("\n===============================================");
        System.out.println("              开始收银");
        System.out.println("===============================================");
        
        String cashier = Main.getStringInput("请输入收银员名称：");
        if (cashier.isEmpty()) {
            cashier = "收银员";
        }
        
        SaleOrder order = saleService.createSaleOrder(cashier);
        System.out.println("\n销售单创建成功！订单号：" + order.getOrderNo());
        
        while (true) {
            System.out.println("\n-----------------------------------------------");
            System.out.println("当前购物清单：");
            displaySaleItems(order);
            System.out.println("-----------------------------------------------");
            System.out.println("商品总数：" + order.getItems().stream().mapToInt(SaleItem::getQuantity).sum() + " 件");
            System.out.println("原价总计：￥" + order.getTotalAmount());
            
            if (order.getDiscount().compareTo(BigDecimal.ZERO) > 0) {
                System.out.println("优惠金额：￥" + order.getDiscount());
            }
            
            System.out.println("应付金额：￥" + order.getFinalAmount());
            System.out.println("-----------------------------------------------");
            
            System.out.println("\n操作选项：");
            System.out.println("1. 扫描商品（添加）");
            System.out.println("2. 删除商品");
            System.out.println("3. 修改商品数量");
            System.out.println("4. 应用优惠");
            System.out.println("5. 结算付款");
            System.out.println("0. 取消");
            
            int action = Main.getIntInput("请选择操作：");
            
            switch (action) {
                case 1:
                    scanProduct(order);
                    break;
                case 2:
                    removeSaleItem(order);
                    break;
                case 3:
                    updateItemQuantity(order);
                    break;
                case 4:
                    applyDiscount(order);
                    break;
                case 5:
                    if (order.getItems().isEmpty()) {
                        System.out.println("请先添加商品！");
                    } else {
                        if (checkout(order)) {
                            return;
                        }
                    }
                    break;
                case 0:
                    System.out.println("已取消销售");
                    return;
                default:
                    System.out.println("无效的选择！");
            }
        }
    }

    private void scanProduct(SaleOrder order) {
        System.out.println("\n--- 扫描商品 ---");
        
        String barcode = Main.getStringInput("请扫描或输入商品条码：");
        Product product = productService.getProductByBarcode(barcode);
        
        if (product == null) {
            System.out.println("商品不存在，条码：" + barcode);
            Main.waitForEnter();
            return;
        }
        
        System.out.println("商品信息：");
        System.out.println("名称：" + product.getName());
        System.out.println("售价：￥" + product.getSalePrice());
        System.out.println("库存：" + product.getStock() + " 件");
        
        if (productService.checkLowStock(product)) {
            System.out.println("【警告】该商品库存不足！");
        }
        
        if (productService.checkExpiringSoon(product)) {
            System.out.println("【警告】该商品临近保质期！");
        }
        
        int quantity = Main.getIntInput("请输入数量（默认1）：");
        if (quantity <= 0) {
            quantity = 1;
        }
        
        if (product.getStock() < quantity) {
            System.out.println("库存不足！当前库存：" + product.getStock() + " 件");
            Main.waitForEnter();
            return;
        }
        
        if (saleService.addSaleItem(order, barcode, quantity)) {
            System.out.println("商品添加成功！");
        } else {
            System.out.println("商品添加失败！");
        }
    }

    private void removeSaleItem(SaleOrder order) {
        if (order.getItems().isEmpty()) {
            System.out.println("购物清单为空！");
            return;
        }
        
        System.out.println("\n当前购物清单：");
        for (int i = 0; i < order.getItems().size(); i++) {
            SaleItem item = order.getItems().get(i);
            System.out.println((i + 1) + ". " + item.getProductName() + " - 数量: " + 
                item.getQuantity() + " - 小计: ￥" + item.getSubtotal());
        }
        
        int index = Main.getIntInput("请输入要删除的商品序号：");
        if (index < 1 || index > order.getItems().size()) {
            System.out.println("无效的序号！");
            return;
        }
        
        saleService.removeSaleItem(order, index - 1);
        System.out.println("商品已删除！");
    }

    private void updateItemQuantity(SaleOrder order) {
        if (order.getItems().isEmpty()) {
            System.out.println("购物清单为空！");
            return;
        }
        
        System.out.println("\n当前购物清单：");
        for (int i = 0; i < order.getItems().size(); i++) {
            SaleItem item = order.getItems().get(i);
            System.out.println((i + 1) + ". " + item.getProductName() + " - 数量: " + 
                item.getQuantity() + " - 小计: ￥" + item.getSubtotal());
        }
        
        int index = Main.getIntInput("请输入要修改的商品序号：");
        if (index < 1 || index > order.getItems().size()) {
            System.out.println("无效的序号！");
            return;
        }
        
        SaleItem item = order.getItems().get(index - 1);
        Product product = productService.getProductByBarcode(item.getBarcode());
        
        int newQuantity = Main.getIntInput("请输入新的数量（当前：" + item.getQuantity() + "）：");
        if (newQuantity <= 0) {
            System.out.println("数量必须大于0！");
            return;
        }
        
        if (product != null && product.getStock() < newQuantity) {
            System.out.println("库存不足！当前库存：" + product.getStock() + " 件");
            return;
        }
        
        saleService.updateItemQuantity(order, index - 1, newQuantity);
        System.out.println("数量已修改！");
    }

    private void applyDiscount(SaleOrder order) {
        System.out.println("\n--- 应用优惠 ---");
        System.out.println("1. 固定金额优惠");
        System.out.println("2. 折扣率优惠（如9折输入90）");
        
        int discountType = Main.getIntInput("请选择优惠类型：");
        
        switch (discountType) {
            case 1:
                double discountAmount = Main.getDoubleInput("请输入优惠金额：");
                if (discountAmount < 0) {
                    System.out.println("优惠金额不能为负数！");
                    return;
                }
                saleService.applyDiscount(order, BigDecimal.valueOf(discountAmount));
                System.out.println("优惠已应用！优惠金额：￥" + discountAmount);
                break;
            case 2:
                int discountPercentage = Main.getIntInput("请输入折扣率（如9折输入90）：");
                if (discountPercentage < 0 || discountPercentage > 100) {
                    System.out.println("折扣率必须在0-100之间！");
                    return;
                }
                saleService.applyPercentageDiscount(order, discountPercentage);
                System.out.println("优惠已应用！折扣：" + discountPercentage + "折");
                break;
            default:
                System.out.println("无效的选择！");
        }
    }

    private boolean checkout(SaleOrder order) {
        System.out.println("\n--- 结算付款 ---");
        System.out.println("应付金额：￥" + order.getFinalAmount());
        
        double received = Main.getDoubleInput("请输入实收金额：");
        BigDecimal receivedAmount = BigDecimal.valueOf(received);
        
        if (receivedAmount.compareTo(order.getFinalAmount()) < 0) {
            System.out.println("实收金额不足！");
            return false;
        }
        
        saleService.calculateChange(order, receivedAmount);
        System.out.println("找零金额：￥" + order.getChangeAmount());
        
        System.out.println("\n请选择支付方式：");
        System.out.println("1. 现金");
        System.out.println("2. 微信支付");
        System.out.println("3. 支付宝");
        System.out.println("4. 银行卡");
        
        int paymentChoice = Main.getIntInput("请选择：");
        String paymentMethod;
        
        switch (paymentChoice) {
            case 1:
                paymentMethod = "现金";
                break;
            case 2:
                paymentMethod = "微信支付";
                break;
            case 3:
                paymentMethod = "支付宝";
                break;
            case 4:
                paymentMethod = "银行卡";
                break;
            default:
                paymentMethod = "现金";
        }
        
        try {
            saleService.confirmSale(order, paymentMethod);
            System.out.println("\n交易完成！");
            
            String receipt = saleService.generateReceipt(order);
            System.out.println(receipt);
            
            Main.waitForEnter();
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println("交易失败：" + e.getMessage());
            return false;
        }
    }

    private void viewSaleOrder() {
        System.out.println("\n--- 查看销售单详情 ---");
        
        String orderNo = Main.getStringInput("请输入销售单号：");
        SaleOrder order = saleService.getSaleOrderByOrderNo(orderNo);
        
        if (order == null) {
            System.out.println("未找到该销售单！");
        } else {
            System.out.println(saleService.generateReceipt(order));
        }
        
        Main.waitForEnter();
    }

    private void listSaleOrders() {
        System.out.println("\n--- 所有销售单列表 ---");
        
        List<SaleOrder> orders = saleService.getAllSaleOrders();
        
        if (orders.isEmpty()) {
            System.out.println("暂无销售单记录！");
        } else {
            System.out.println("----------------------------------------------------------------------------------------");
            System.out.printf("%-20s %-12s %-10s %-10s %-12s %-20s\n",
                "订单号", "原价", "优惠", "实付", "收银员", "创建时间");
            System.out.println("----------------------------------------------------------------------------------------");
            
            for (SaleOrder o : orders) {
                System.out.printf("%-20s %-12.2f %-10.2f %-10.2f %-12s %-20s\n",
                    o.getOrderNo(),
                    o.getTotalAmount(),
                    o.getDiscount(),
                    o.getFinalAmount(),
                    o.getCashier(),
                    DateUtil.formatDateTime(o.getCreateTime())
                );
            }
            System.out.println("----------------------------------------------------------------------------------------");
        }
        
        Main.waitForEnter();
    }

    private void displaySaleItems(SaleOrder order) {
        if (order.getItems().isEmpty()) {
            System.out.println("（暂无商品）");
            return;
        }
        
        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("%-4s %-12s %-15s %-8s %-10s %-10s\n",
            "序号", "条码", "商品名称", "数量", "单价", "小计");
        System.out.println("--------------------------------------------------------------------------------");
        
        for (int i = 0; i < order.getItems().size(); i++) {
            SaleItem item = order.getItems().get(i);
            System.out.printf("%-4d %-12s %-15s %-8d %-10.2f %-10.2f\n",
                i + 1,
                item.getBarcode(),
                truncate(item.getProductName(), 15),
                item.getQuantity(),
                item.getSalePrice(),
                item.getSubtotal()
            );
        }
        System.out.println("--------------------------------------------------------------------------------");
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
