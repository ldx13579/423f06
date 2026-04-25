package com.supermarket.ui;

import com.supermarket.entity.Product;
import com.supermarket.entity.PurchaseItem;
import com.supermarket.entity.PurchaseOrder;
import com.supermarket.entity.Supplier;
import com.supermarket.service.ProductService;
import com.supermarket.service.PurchaseService;
import com.supermarket.service.SupplierService;
import com.supermarket.util.DateUtil;

import java.math.BigDecimal;
import java.util.List;

public class PurchaseMenu {
    private PurchaseService purchaseService = new PurchaseService();
    private SupplierService supplierService = new SupplierService();
    private ProductService productService = new ProductService();

    public void show() {
        while (true) {
            showMenu();
            int choice = Main.getIntInput("请选择操作：");
            
            switch (choice) {
                case 1:
                    createPurchaseOrder();
                    break;
                case 2:
                    viewPurchaseOrder();
                    break;
                case 3:
                    listPurchaseOrders();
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
        System.out.println("              采购入库管理");
        System.out.println("===============================================");
        System.out.println("1. 新建采购入库单");
        System.out.println("2. 查看采购单详情");
        System.out.println("3. 查看所有采购单");
        System.out.println("0. 返回主菜单");
        System.out.println("===============================================");
    }

    private void createPurchaseOrder() {
        System.out.println("\n--- 新建采购入库单 ---");
        
        System.out.println("\n供应商列表：");
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        if (suppliers.isEmpty()) {
            System.out.println("暂无供应商，请先添加供应商！");
            Main.waitForEnter();
            return;
        }
        
        System.out.println("---------------------------------------");
        for (Supplier s : suppliers) {
            System.out.println("ID: " + s.getId() + " | 名称: " + s.getName() + " | 供应品类: " + s.getSupplyCategory());
        }
        System.out.println("---------------------------------------");
        
        long supplierId = Main.getIntInput("请选择供应商ID：");
        Supplier supplier = supplierService.getSupplierById(supplierId);
        
        if (supplier == null) {
            System.out.println("供应商不存在！");
            Main.waitForEnter();
            return;
        }
        
        String operator = Main.getStringInput("请输入操作员名称：");
        if (operator.isEmpty()) {
            operator = "系统管理员";
        }
        
        PurchaseOrder order = purchaseService.createPurchaseOrder(supplierId, operator);
        System.out.println("\n采购单创建成功！订单号：" + order.getOrderNo());
        
        while (true) {
            System.out.println("\n---------------------------------------");
            System.out.println("当前采购单商品：");
            displayPurchaseItems(order);
            System.out.println("---------------------------------------");
            System.out.println("当前总金额：￥" + order.getTotalAmount());
            System.out.println("\n操作选项：");
            System.out.println("1. 添加商品");
            System.out.println("2. 删除商品");
            System.out.println("3. 确认入库");
            System.out.println("0. 取消");
            
            int action = Main.getIntInput("请选择操作：");
            
            switch (action) {
                case 1:
                    addPurchaseItem(order);
                    break;
                case 2:
                    removePurchaseItem(order);
                    break;
                case 3:
                    if (order.getItems().isEmpty()) {
                        System.out.println("请先添加商品！");
                    } else {
                        try {
                            purchaseService.confirmPurchase(order);
                            System.out.println("\n采购入库确认成功！");
                            System.out.println("订单号：" + order.getOrderNo());
                            System.out.println("总金额：￥" + order.getTotalAmount());
                            System.out.println("商品数量：" + order.getItems().size() + " 种");
                            Main.waitForEnter();
                            return;
                        } catch (IllegalArgumentException e) {
                            System.out.println("确认失败：" + e.getMessage());
                        }
                    }
                    break;
                case 0:
                    System.out.println("已取消采购入库");
                    return;
                default:
                    System.out.println("无效的选择！");
            }
        }
    }

    private void addPurchaseItem(PurchaseOrder order) {
        System.out.println("\n--- 添加商品 ---");
        
        String barcode = Main.getStringInput("请输入商品条码：");
        Product product = productService.getProductByBarcode(barcode);
        
        if (product == null) {
            System.out.println("商品不存在，条码：" + barcode);
            Main.waitForEnter();
            return;
        }
        
        System.out.println("商品信息：");
        System.out.println("名称：" + product.getName());
        System.out.println("分类：" + product.getCategory());
        System.out.println("当前进价：￥" + product.getPurchasePrice());
        
        int quantity = Main.getIntInput("请输入采购数量：");
        if (quantity <= 0) {
            System.out.println("数量必须大于0！");
            return;
        }
        
        String priceStr = Main.getStringInput("请输入采购进价（直接回车使用当前进价）：");
        BigDecimal purchasePrice;
        if (priceStr.isEmpty()) {
            purchasePrice = product.getPurchasePrice();
        } else {
            try {
                purchasePrice = new BigDecimal(priceStr);
            } catch (NumberFormatException e) {
                System.out.println("价格格式无效！");
                return;
            }
        }
        
        purchaseService.addPurchaseItem(order, barcode, quantity, purchasePrice);
        System.out.println("商品添加成功！");
    }

    private void removePurchaseItem(PurchaseOrder order) {
        if (order.getItems().isEmpty()) {
            System.out.println("采购单中没有商品！");
            return;
        }
        
        System.out.println("\n当前商品列表：");
        for (int i = 0; i < order.getItems().size(); i++) {
            PurchaseItem item = order.getItems().get(i);
            System.out.println((i + 1) + ". " + item.getProductName() + " - 数量: " + 
                item.getQuantity() + " - 小计: ￥" + item.getSubtotal());
        }
        
        int index = Main.getIntInput("请输入要删除的商品序号：");
        if (index < 1 || index > order.getItems().size()) {
            System.out.println("无效的序号！");
            return;
        }
        
        purchaseService.removePurchaseItem(order, index - 1);
        System.out.println("商品已删除！");
    }

    private void viewPurchaseOrder() {
        System.out.println("\n--- 查看采购单详情 ---");
        
        String orderNo = Main.getStringInput("请输入采购单号：");
        PurchaseOrder order = purchaseService.getPurchaseOrderByOrderNo(orderNo);
        
        if (order == null) {
            System.out.println("未找到该采购单！");
        } else {
            displayPurchaseOrder(order);
        }
        
        Main.waitForEnter();
    }

    private void listPurchaseOrders() {
        System.out.println("\n--- 所有采购单列表 ---");
        
        List<PurchaseOrder> orders = purchaseService.getAllPurchaseOrders();
        
        if (orders.isEmpty()) {
            System.out.println("暂无采购单记录！");
        } else {
            System.out.println("----------------------------------------------------------------------------------------");
            System.out.printf("%-20s %-15s %-12s %-12s %-20s\n",
                "订单号", "供应商", "总金额", "操作员", "创建时间");
            System.out.println("----------------------------------------------------------------------------------------");
            
            for (PurchaseOrder o : orders) {
                System.out.printf("%-20s %-15s %-12.2f %-12s %-20s\n",
                    o.getOrderNo(),
                    truncate(o.getSupplierName(), 15),
                    o.getTotalAmount(),
                    o.getOperator(),
                    DateUtil.formatDateTime(o.getCreateTime())
                );
            }
            System.out.println("----------------------------------------------------------------------------------------");
        }
        
        Main.waitForEnter();
    }

    private void displayPurchaseItems(PurchaseOrder order) {
        if (order.getItems().isEmpty()) {
            System.out.println("（无商品）");
            return;
        }
        
        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("%-4s %-12s %-15s %-8s %-10s %-10s\n",
            "序号", "条码", "商品名称", "数量", "进价", "小计");
        System.out.println("--------------------------------------------------------------------------------");
        
        for (int i = 0; i < order.getItems().size(); i++) {
            PurchaseItem item = order.getItems().get(i);
            System.out.printf("%-4d %-12s %-15s %-8d %-10.2f %-10.2f\n",
                i + 1,
                item.getBarcode(),
                truncate(item.getProductName(), 15),
                item.getQuantity(),
                item.getPurchasePrice(),
                item.getSubtotal()
            );
        }
        System.out.println("--------------------------------------------------------------------------------");
    }

    private void displayPurchaseOrder(PurchaseOrder order) {
        System.out.println("\n===============================================");
        System.out.println("              采购单详情");
        System.out.println("===============================================");
        System.out.println("订单号：" + order.getOrderNo());
        System.out.println("供应商：" + order.getSupplierName());
        System.out.println("操作员：" + order.getOperator());
        System.out.println("创建时间：" + DateUtil.formatDateTime(order.getCreateTime()));
        System.out.println("-----------------------------------------------");
        
        displayPurchaseItems(order);
        
        System.out.println("-----------------------------------------------");
        System.out.println("总金额：￥" + order.getTotalAmount());
        System.out.println("===============================================");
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
