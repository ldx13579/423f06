package com.supermarket.entity;

import java.math.BigDecimal;

public class SaleItem {
    private Long id;
    private Long saleOrderId;
    private Long productId;
    private String productName;
    private String barcode;
    private int quantity;
    private BigDecimal salePrice;
    private BigDecimal subtotal;

    public SaleItem() {
    }

    public SaleItem(Long productId, String productName, String barcode, 
                    int quantity, BigDecimal salePrice) {
        this.productId = productId;
        this.productName = productName;
        this.barcode = barcode;
        this.quantity = quantity;
        this.salePrice = salePrice;
        this.subtotal = salePrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSaleOrderId() {
        return saleOrderId;
    }

    public void setSaleOrderId(Long saleOrderId) {
        this.saleOrderId = saleOrderId;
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
        if (salePrice != null) {
            this.subtotal = salePrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
        this.subtotal = salePrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public String toString() {
        return "SaleItem{" +
                "id=" + id +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", salePrice=" + salePrice +
                ", subtotal=" + subtotal +
                '}';
    }
}
