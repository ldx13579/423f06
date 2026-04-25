package com.supermarket.service;

import com.supermarket.dao.ProductDAO;
import com.supermarket.dao.impl.ProductDAOImpl;
import com.supermarket.entity.Product;
import com.supermarket.util.DateUtil;

import java.util.List;

public class ProductService {
    private ProductDAO productDAO = new ProductDAOImpl();
    private static final int EXPIRATION_WARNING_DAYS = 7;

    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("产品信息不能为空");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("产品名称不能为空");
        }
        if (product.getBarcode() == null || product.getBarcode().trim().isEmpty()) {
            throw new IllegalArgumentException("产品条码不能为空");
        }
        
        Product existingProduct = productDAO.findByBarcode(product.getBarcode());
        if (existingProduct != null) {
            throw new IllegalArgumentException("该条码已存在");
        }
        
        productDAO.add(product);
    }

    public void updateProduct(Product product) {
        if (product == null || product.getId() == null) {
            throw new IllegalArgumentException("产品信息或ID不能为空");
        }
        productDAO.update(product);
    }

    public void deleteProduct(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("产品ID不能为空");
        }
        productDAO.delete(id);
    }

    public Product getProductById(Long id) {
        return productDAO.findById(id);
    }

    public Product getProductByBarcode(String barcode) {
        return productDAO.findByBarcode(barcode);
    }

    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    public List<Product> getProductsByCategory(String category) {
        return productDAO.findByCategory(category);
    }

    public List<Product> searchProducts(String keyword) {
        return productDAO.searchByName(keyword);
    }

    public List<Product> getLowStockProducts() {
        return productDAO.findLowStock();
    }

    public List<Product> getExpiringSoonProducts() {
        return productDAO.findExpiringSoon(EXPIRATION_WARNING_DAYS);
    }

    public List<Product> getExpiringSoonProducts(int warningDays) {
        return productDAO.findExpiringSoon(warningDays);
    }

    public void updateStock(Long productId, int quantity) {
        productDAO.updateStock(productId, quantity);
    }

    public boolean checkLowStock(Product product) {
        if (product == null) {
            return false;
        }
        return product.getStock() <= product.getMinStock();
    }

    public boolean checkExpiringSoon(Product product) {
        if (product == null || product.getExpirationDate() == null) {
            return false;
        }
        return DateUtil.isExpiringSoon(product.getExpirationDate(), EXPIRATION_WARNING_DAYS);
    }

    public boolean checkExpired(Product product) {
        if (product == null || product.getExpirationDate() == null) {
            return false;
        }
        return DateUtil.isExpired(product.getExpirationDate());
    }
}
