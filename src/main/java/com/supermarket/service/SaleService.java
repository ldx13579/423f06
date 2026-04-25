package com.supermarket.service;

import com.supermarket.dao.ProductDAO;
import com.supermarket.dao.SaleOrderDAO;
import com.supermarket.dao.impl.ProductDAOImpl;
import com.supermarket.dao.impl.SaleOrderDAOImpl;
import com.supermarket.entity.Product;
import com.supermarket.entity.SaleItem;
import com.supermarket.entity.SaleOrder;
import com.supermarket.util.DateUtil;
import com.supermarket.util.OrderNoGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class SaleService {
    private SaleOrderDAO saleOrderDAO = new SaleOrderDAOImpl();
    private ProductDAO productDAO = new ProductDAOImpl();
    private ProductService productService = new ProductService();

    public SaleOrder createSaleOrder(String cashier) {
        String orderNo = OrderNoGenerator.generateSaleOrderNo();
        return new SaleOrder(orderNo, cashier);
    }

    public boolean addSaleItem(SaleOrder order, String barcode) {
        return addSaleItem(order, barcode, 1);
    }

    public boolean addSaleItem(SaleOrder order, String barcode, int quantity) {
        if (order == null) {
            return false;
        }
        
        Product product = productService.getProductByBarcode(barcode);
        if (product == null) {
            return false;
        }
        
        if (product.getStock() < quantity) {
            return false;
        }
        
        for (SaleItem item : order.getItems()) {
            if (item.getBarcode().equals(barcode)) {
                item.setQuantity(item.getQuantity() + quantity);
                return true;
            }
        }
        
        SaleItem item = new SaleItem(
            product.getId(),
            product.getName(),
            product.getBarcode(),
            quantity,
            product.getSalePrice()
        );
        order.addItem(item);
        return true;
    }

    public void removeSaleItem(SaleOrder order, int index) {
        if (index >= 0 && index < order.getItems().size()) {
            order.removeItem(index);
        }
    }

    public void updateItemQuantity(SaleOrder order, int index, int quantity) {
        if (index >= 0 && index < order.getItems().size() && quantity > 0) {
            SaleItem item = order.getItems().get(index);
            item.setQuantity(quantity);
        }
    }

    public void applyDiscount(SaleOrder order, BigDecimal discount) {
        if (order != null && discount != null && discount.compareTo(BigDecimal.ZERO) >= 0) {
            order.applyDiscount(discount);
        }
    }

    public void applyPercentageDiscount(SaleOrder order, double percentage) {
        if (order != null && percentage >= 0 && percentage <= 100) {
            BigDecimal discount = order.getTotalAmount()
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
            order.applyDiscount(discount);
        }
    }

    public void calculateChange(SaleOrder order, BigDecimal receivedAmount) {
        if (order != null && receivedAmount != null && 
            receivedAmount.compareTo(order.getFinalAmount()) >= 0) {
            order.calculateChange(receivedAmount);
        }
    }

    public void confirmSale(SaleOrder order, String paymentMethod) {
        if (order == null) {
            throw new IllegalArgumentException("销售单不能为空");
        }
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("销售单没有商品");
        }
        if (order.getReceivedAmount() == null) {
            throw new IllegalArgumentException("未收到付款");
        }
        
        order.setPaymentMethod(paymentMethod);
        saleOrderDAO.add(order);
        
        for (SaleItem item : order.getItems()) {
            productService.updateStock(item.getProductId(), -item.getQuantity());
        }
    }

    public String generateReceipt(SaleOrder order) {
        if (order == null) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("\n===============================================\n");
        sb.append("            超市购物小票\n");
        sb.append("===============================================\n");
        sb.append("订单号: ").append(order.getOrderNo()).append("\n");
        sb.append("时间: ").append(DateUtil.formatDateTime(order.getCreateTime())).append("\n");
        sb.append("收银员: ").append(order.getCashier()).append("\n");
        sb.append("-----------------------------------------------\n");
        sb.append(String.format("%-15s %-5s %-8s %-8s\n", 
            "商品", "数量", "单价", "小计"));
        sb.append("-----------------------------------------------\n");
        
        for (SaleItem item : order.getItems()) {
            sb.append(String.format("%-15s %-5d %-8.2f %-8.2f\n",
                truncate(item.getProductName(), 15),
                item.getQuantity(),
                item.getSalePrice(),
                item.getSubtotal()));
        }
        
        sb.append("-----------------------------------------------\n");
        sb.append(String.format("商品总数: %d 件\n", 
            order.getItems().stream().mapToInt(SaleItem::getQuantity).sum()));
        sb.append(String.format("原价总计: ￥%.2f\n", order.getTotalAmount()));
        
        if (order.getDiscount().compareTo(BigDecimal.ZERO) > 0) {
            sb.append(String.format("优惠金额: ￥%.2f\n", order.getDiscount()));
        }
        
        sb.append(String.format("应付金额: ￥%.2f\n", order.getFinalAmount()));
        sb.append(String.format("实收金额: ￥%.2f\n", order.getReceivedAmount()));
        sb.append(String.format("找零金额: ￥%.2f\n", order.getChangeAmount()));
        sb.append("-----------------------------------------------\n");
        sb.append("支付方式: ").append(order.getPaymentMethod() != null ? order.getPaymentMethod() : "现金").append("\n");
        sb.append("===============================================\n");
        sb.append("            感谢您的光临，欢迎下次再来！\n");
        sb.append("===============================================\n\n");
        
        return sb.toString();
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

    public SaleOrder getSaleOrderById(Long id) {
        return saleOrderDAO.findById(id);
    }

    public SaleOrder getSaleOrderByOrderNo(String orderNo) {
        return saleOrderDAO.findByOrderNo(orderNo);
    }

    public List<SaleOrder> getAllSaleOrders() {
        return saleOrderDAO.findAll();
    }

    public List<SaleOrder> getSaleOrdersByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return saleOrderDAO.findByTimeRange(startTime, endTime);
    }

    public List<SaleOrder> getSaleOrdersByCashier(String cashier) {
        return saleOrderDAO.findByCashier(cashier);
    }
}
