package com.supermarket.service;

import com.supermarket.dao.ProductDAO;
import com.supermarket.dao.PurchaseOrderDAO;
import com.supermarket.dao.impl.ProductDAOImpl;
import com.supermarket.dao.impl.PurchaseOrderDAOImpl;
import com.supermarket.entity.Product;
import com.supermarket.entity.PurchaseItem;
import com.supermarket.entity.PurchaseOrder;
import com.supermarket.entity.Supplier;
import com.supermarket.util.OrderNoGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PurchaseService {
    private PurchaseOrderDAO purchaseOrderDAO = new PurchaseOrderDAOImpl();
    private ProductDAO productDAO = new ProductDAOImpl();
    private SupplierService supplierService = new SupplierService();
    private ProductService productService = new ProductService();

    public PurchaseOrder createPurchaseOrder(Long supplierId, String operator) {
        Supplier supplier = supplierService.getSupplierById(supplierId);
        if (supplier == null) {
            throw new IllegalArgumentException("供应商不存在");
        }
        
        String orderNo = OrderNoGenerator.generatePurchaseOrderNo();
        PurchaseOrder order = new PurchaseOrder(orderNo, supplierId, supplier.getName(), operator);
        return order;
    }

    public void addPurchaseItem(PurchaseOrder order, String barcode, int quantity, BigDecimal purchasePrice) {
        Product product = productService.getProductByBarcode(barcode);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在，条码: " + barcode);
        }
        
        PurchaseItem item = new PurchaseItem(
            product.getId(),
            product.getName(),
            product.getBarcode(),
            quantity,
            purchasePrice
        );
        order.addItem(item);
    }

    public void removePurchaseItem(PurchaseOrder order, int index) {
        if (index >= 0 && index < order.getItems().size()) {
            order.getItems().remove(index);
        }
    }

    public void confirmPurchase(PurchaseOrder order) {
        if (order == null) {
            throw new IllegalArgumentException("采购单不能为空");
        }
        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException("采购单没有商品");
        }
        
        purchaseOrderDAO.add(order);
        
        for (PurchaseItem item : order.getItems()) {
            productService.updateStock(item.getProductId(), item.getQuantity());
        }
        
        Supplier supplier = supplierService.getSupplierById(order.getSupplierId());
        if (supplier != null) {
            String record = String.format("采购入库，订单号：%s，总金额：￥%.2f，商品数量：%d件",
                order.getOrderNo(), order.getTotalAmount(), order.getItems().size());
            supplierService.addCooperationRecord(order.getSupplierId(), record);
        }
    }

    public PurchaseOrder getPurchaseOrderById(Long id) {
        return purchaseOrderDAO.findById(id);
    }

    public PurchaseOrder getPurchaseOrderByOrderNo(String orderNo) {
        return purchaseOrderDAO.findByOrderNo(orderNo);
    }

    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderDAO.findAll();
    }

    public List<PurchaseOrder> getPurchaseOrdersBySupplier(Long supplierId) {
        return purchaseOrderDAO.findBySupplierId(supplierId);
    }

    public List<PurchaseOrder> getPurchaseOrdersByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return purchaseOrderDAO.findByTimeRange(startTime, endTime);
    }
}
