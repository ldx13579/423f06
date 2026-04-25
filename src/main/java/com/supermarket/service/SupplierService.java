package com.supermarket.service;

import com.supermarket.dao.SupplierDAO;
import com.supermarket.dao.impl.SupplierDAOImpl;
import com.supermarket.entity.Supplier;

import java.util.List;

public class SupplierService {
    private SupplierDAO supplierDAO = new SupplierDAOImpl();

    public void addSupplier(Supplier supplier) {
        if (supplier == null) {
            throw new IllegalArgumentException("供应商信息不能为空");
        }
        if (supplier.getName() == null || supplier.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("供应商名称不能为空");
        }
        supplierDAO.add(supplier);
    }

    public void updateSupplier(Supplier supplier) {
        if (supplier == null || supplier.getId() == null) {
            throw new IllegalArgumentException("供应商信息或ID不能为空");
        }
        supplierDAO.update(supplier);
    }

    public void deleteSupplier(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("供应商ID不能为空");
        }
        supplierDAO.delete(id);
    }

    public Supplier getSupplierById(Long id) {
        return supplierDAO.findById(id);
    }

    public List<Supplier> getAllSuppliers() {
        return supplierDAO.findAll();
    }

    public List<Supplier> searchSuppliers(String keyword) {
        return supplierDAO.findByName(keyword);
    }

    public List<Supplier> getSuppliersByCategory(String category) {
        return supplierDAO.findBySupplyCategory(category);
    }

    public void addCooperationRecord(Long supplierId, String record) {
        Supplier supplier = supplierDAO.findById(supplierId);
        if (supplier == null) {
            throw new IllegalArgumentException("供应商不存在");
        }
        
        String existingRecord = supplier.getCooperationRecord();
        if (existingRecord == null) {
            existingRecord = "";
        }
        String newRecord = existingRecord + (existingRecord.isEmpty() ? "" : "\n") + 
                          java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + 
                          " - " + record;
        supplier.setCooperationRecord(newRecord);
        supplierDAO.update(supplier);
    }
}
