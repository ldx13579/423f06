package com.supermarket.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrder {
    private Long id;
    private String orderNo;
    private Long supplierId;
    private String supplierName;
    private BigDecimal totalAmount;
    private LocalDateTime createTime;
    private String operator;
    private String remark;
    private List<PurchaseItem> items = new ArrayList<>();

    public PurchaseOrder() {
    }

    public PurchaseOrder(String orderNo, Long supplierId, String supplierName, String operator) {
        this.orderNo = orderNo;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.operator = operator;
        this.createTime = LocalDateTime.now();
        this.totalAmount = BigDecimal.ZERO;
    }

    public void addItem(PurchaseItem item) {
        items.add(item);
        calculateTotalAmount();
    }

    private void calculateTotalAmount() {
        totalAmount = items.stream()
                .map(PurchaseItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<PurchaseItem> getItems() {
        return items;
    }

    public void setItems(List<PurchaseItem> items) {
        this.items = items;
        calculateTotalAmount();
    }

    @Override
    public String toString() {
        return "PurchaseOrder{" +
                "id=" + id +
                ", orderNo='" + orderNo + '\'' +
                ", supplierName='" + supplierName + '\'' +
                ", totalAmount=" + totalAmount +
                ", createTime=" + createTime +
                '}';
    }
}
