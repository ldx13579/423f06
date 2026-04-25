package com.supermarket.dao.impl;

import com.supermarket.dao.PurchaseOrderDAO;
import com.supermarket.entity.PurchaseItem;
import com.supermarket.entity.PurchaseOrder;
import com.supermarket.util.DBUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderDAOImpl implements PurchaseOrderDAO {

    @Override
    public void add(PurchaseOrder purchaseOrder) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            String orderSql = "INSERT INTO purchase_orders (order_no, supplier_id, supplier_name, total_amount, operator, remark) VALUES (?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, purchaseOrder.getOrderNo());
            pstmt.setLong(2, purchaseOrder.getSupplierId());
            pstmt.setString(3, purchaseOrder.getSupplierName());
            pstmt.setBigDecimal(4, purchaseOrder.getTotalAmount());
            pstmt.setString(5, purchaseOrder.getOperator());
            pstmt.setString(6, purchaseOrder.getRemark());
            pstmt.executeUpdate();

            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                purchaseOrder.setId(rs.getLong(1));
            }

            String itemSql = "INSERT INTO purchase_items (purchase_order_id, product_id, product_name, barcode, quantity, purchase_price, subtotal) VALUES (?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(itemSql);
            for (PurchaseItem item : purchaseOrder.getItems()) {
                item.setPurchaseOrderId(purchaseOrder.getId());
                pstmt.setLong(1, item.getPurchaseOrderId());
                pstmt.setLong(2, item.getProductId());
                pstmt.setString(3, item.getProductName());
                pstmt.setString(4, item.getBarcode());
                pstmt.setInt(5, item.getQuantity());
                pstmt.setBigDecimal(6, item.getPurchasePrice());
                pstmt.setBigDecimal(7, item.getSubtotal());
                pstmt.addBatch();
            }
            pstmt.executeBatch();

            conn.commit();
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBUtil.close(conn, pstmt, rs);
        }
    }

    @Override
    public PurchaseOrder findById(Long id) {
        String sql = "SELECT * FROM purchase_orders WHERE id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        PurchaseOrder purchaseOrder = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                purchaseOrder = mapRowToPurchaseOrder(rs);
                purchaseOrder.setItems(findItemsByOrderId(purchaseOrder.getId(), conn));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return purchaseOrder;
    }

    @Override
    public PurchaseOrder findByOrderNo(String orderNo) {
        String sql = "SELECT * FROM purchase_orders WHERE order_no=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        PurchaseOrder purchaseOrder = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, orderNo);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                purchaseOrder = mapRowToPurchaseOrder(rs);
                purchaseOrder.setItems(findItemsByOrderId(purchaseOrder.getId(), conn));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return purchaseOrder;
    }

    @Override
    public List<PurchaseOrder> findAll() {
        String sql = "SELECT * FROM purchase_orders ORDER BY create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<PurchaseOrder> orders = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                PurchaseOrder order = mapRowToPurchaseOrder(rs);
                order.setItems(findItemsByOrderId(order.getId(), conn));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return orders;
    }

    @Override
    public List<PurchaseOrder> findBySupplierId(Long supplierId) {
        String sql = "SELECT * FROM purchase_orders WHERE supplier_id=? ORDER BY create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<PurchaseOrder> orders = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, supplierId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                PurchaseOrder order = mapRowToPurchaseOrder(rs);
                order.setItems(findItemsByOrderId(order.getId(), conn));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return orders;
    }

    @Override
    public List<PurchaseOrder> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT * FROM purchase_orders WHERE create_time >= ? AND create_time <= ? ORDER BY create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<PurchaseOrder> orders = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, Timestamp.valueOf(startTime));
            pstmt.setTimestamp(2, Timestamp.valueOf(endTime));
            rs = pstmt.executeQuery();
            while (rs.next()) {
                PurchaseOrder order = mapRowToPurchaseOrder(rs);
                order.setItems(findItemsByOrderId(order.getId(), conn));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return orders;
    }

    private List<PurchaseItem> findItemsByOrderId(Long orderId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM purchase_items WHERE purchase_order_id=?";
        List<PurchaseItem> items = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRowToPurchaseItem(rs));
                }
            }
        }
        return items;
    }

    private PurchaseOrder mapRowToPurchaseOrder(ResultSet rs) throws SQLException {
        PurchaseOrder order = new PurchaseOrder();
        order.setId(rs.getLong("id"));
        order.setOrderNo(rs.getString("order_no"));
        order.setSupplierId(rs.getLong("supplier_id"));
        order.setSupplierName(rs.getString("supplier_name"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setOperator(rs.getString("operator"));
        order.setRemark(rs.getString("remark"));
        Timestamp createTime = rs.getTimestamp("create_time");
        if (createTime != null) {
            order.setCreateTime(createTime.toLocalDateTime());
        }
        return order;
    }

    private PurchaseItem mapRowToPurchaseItem(ResultSet rs) throws SQLException {
        PurchaseItem item = new PurchaseItem();
        item.setId(rs.getLong("id"));
        item.setPurchaseOrderId(rs.getLong("purchase_order_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setBarcode(rs.getString("barcode"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPurchasePrice(rs.getBigDecimal("purchase_price"));
        item.setSubtotal(rs.getBigDecimal("subtotal"));
        return item;
    }
}
