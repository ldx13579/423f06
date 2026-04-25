package com.supermarket.dao;

import com.supermarket.entity.SaleOrder;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleOrderDAO {
    void add(SaleOrder saleOrder);
    SaleOrder findById(Long id);
    SaleOrder findByOrderNo(String orderNo);
    List<SaleOrder> findAll();
    List<SaleOrder> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    List<SaleOrder> findByCashier(String cashier);
}
