package com.supermarket.dao;

import com.supermarket.entity.Product;
import java.util.List;

public interface ProductDAO {
    void add(Product product);
    void update(Product product);
    void delete(Long id);
    Product findById(Long id);
    Product findByBarcode(String barcode);
    List<Product> findAll();
    List<Product> findByCategory(String category);
    List<Product> findLowStock();
    List<Product> findExpiringSoon(int warningDays);
    List<Product> searchByName(String keyword);
    void updateStock(Long productId, int quantity);
}
