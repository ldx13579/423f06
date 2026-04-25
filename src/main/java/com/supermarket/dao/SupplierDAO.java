package com.supermarket.dao;

import com.supermarket.entity.Supplier;
import java.util.List;

public interface SupplierDAO {
    void add(Supplier supplier);
    void update(Supplier supplier);
    void delete(Long id);
    Supplier findById(Long id);
    List<Supplier> findAll();
    List<Supplier> findByName(String keyword);
    List<Supplier> findBySupplyCategory(String category);
}
