package com.supermarket.dao;

import com.supermarket.entity.PurchaseOrder;
import java.time.LocalDateTime;
import java.util.List;

public interface PurchaseOrderDAO {
    void add(PurchaseOrder purchaseOrder);
    PurchaseOrder findById(Long id);
    PurchaseOrder findByOrderNo(String orderNo);
    List<PurchaseOrder> findAll();
    List<PurchaseOrder> findBySupplierId(Long supplierId);
    List<PurchaseOrder> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
}
