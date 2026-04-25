package com.supermarket.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Product {
    private Long id;
    private String name;
    private String barcode;
    private String category;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private int stock;
    private int minStock;
    private LocalDate expirationDate;
    private boolean isExpirationWarning;

    public Product() {
    }

    public Product(String name, String barcode, String category, BigDecimal purchasePrice, 
                   BigDecimal salePrice, int stock, int minStock, LocalDate expirationDate) {
        this.name = name;
        this.barcode = barcode;
        this.category = category;
        this.purchasePrice = purchasePrice;
        this.salePrice = salePrice;
        this.stock = stock;
        this.minStock = minStock;
        this.expirationDate = expirationDate;
        this.isExpirationWarning = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getMinStock() {
        return minStock;
    }

    public void setMinStock(int minStock) {
        this.minStock = minStock;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public boolean isExpirationWarning() {
        return isExpirationWarning;
    }

    public void setExpirationWarning(boolean expirationWarning) {
        isExpirationWarning = expirationWarning;
    }

    public boolean isLowStock() {
        return stock <= minStock;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", barcode='" + barcode + '\'' +
                ", category='" + category + '\'' +
                ", purchasePrice=" + purchasePrice +
                ", salePrice=" + salePrice +
                ", stock=" + stock +
                ", minStock=" + minStock +
                ", expirationDate=" + expirationDate +
                '}';
    }
}
