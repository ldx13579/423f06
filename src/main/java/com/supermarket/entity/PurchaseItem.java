package com.supermarket.entity;

import java.math.BigDecimal;

public class PurchaseItem {
    private Long id;
    private Long purchaseOrderId;
    private Long productId;
    private String productName;
    private String barcode;
    private int quantity;
    private BigDecimal purchasePrice;
    private BigDecimal subtotal;

    public PurchaseItem() {
    }

    public PurchaseItem(Long productId, String productName, String barcode, 
                        int quantity, BigDecimal purchasePrice) {
        this.productId = productId;
        this.productName = productName;
        this.barcode = barcode;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.subtotal = purchasePrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPurchaseOrderId() {
        return purchaseOrderId;
    }

    public void setPurchaseOrderId(Long purchaseOrderId) {
        this.purchaseOrderId = purchaseOrderId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        if (purchasePrice != null) {
            this.subtotal = purchasePrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
        this.subtotal = purchasePrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public String toString() {
        return "PurchaseItem{" +
                "id=" + id +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", purchasePrice=" + purchasePrice +
                ", subtotal=" + subtotal +
                '}';
    }
}
