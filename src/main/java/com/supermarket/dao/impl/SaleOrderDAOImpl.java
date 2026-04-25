package com.supermarket.dao.impl;

import com.supermarket.dao.SaleOrderDAO;
import com.supermarket.entity.SaleItem;
import com.supermarket.entity.SaleOrder;
import com.supermarket.util.DBUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SaleOrderDAOImpl implements SaleOrderDAO {

    @Override
    public void add(SaleOrder saleOrder) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            String orderSql = "INSERT INTO sale_orders (order_no, total_amount, discount, final_amount, received_amount, change_amount, cashier, payment_method) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, saleOrder.getOrderNo());
            pstmt.setBigDecimal(2, saleOrder.getTotalAmount());
            pstmt.setBigDecimal(3, saleOrder.getDiscount());
            pstmt.setBigDecimal(4, saleOrder.getFinalAmount());
            pstmt.setBigDecimal(5, saleOrder.getReceivedAmount());
            pstmt.setBigDecimal(6, saleOrder.getChangeAmount());
            pstmt.setString(7, saleOrder.getCashier());
            pstmt.setString(8, saleOrder.getPaymentMethod());
            pstmt.executeUpdate();

            rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                saleOrder.setId(rs.getLong(1));
            }

            String itemSql = "INSERT INTO sale_items (sale_order_id, product_id, product_name, barcode, quantity, sale_price, subtotal) VALUES (?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(itemSql);
            for (SaleItem item : saleOrder.getItems()) {
                item.setSaleOrderId(saleOrder.getId());
                pstmt.setLong(1, item.getSaleOrderId());
                pstmt.setLong(2, item.getProductId());
                pstmt.setString(3, item.getProductName());
                pstmt.setString(4, item.getBarcode());
                pstmt.setInt(5, item.getQuantity());
                pstmt.setBigDecimal(6, item.getSalePrice());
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
    public SaleOrder findById(Long id) {
        String sql = "SELECT * FROM sale_orders WHERE id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        SaleOrder saleOrder = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                saleOrder = mapRowToSaleOrder(rs);
                saleOrder.setItems(findItemsByOrderId(saleOrder.getId(), conn));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return saleOrder;
    }

    @Override
    public SaleOrder findByOrderNo(String orderNo) {
        String sql = "SELECT * FROM sale_orders WHERE order_no=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        SaleOrder saleOrder = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, orderNo);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                saleOrder = mapRowToSaleOrder(rs);
                saleOrder.setItems(findItemsByOrderId(saleOrder.getId(), conn));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return saleOrder;
    }

    @Override
    public List<SaleOrder> findAll() {
        String sql = "SELECT * FROM sale_orders ORDER BY create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SaleOrder> orders = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                SaleOrder order = mapRowToSaleOrder(rs);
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
    public List<SaleOrder> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT * FROM sale_orders WHERE create_time >= ? AND create_time <= ? ORDER BY create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SaleOrder> orders = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, Timestamp.valueOf(startTime));
            pstmt.setTimestamp(2, Timestamp.valueOf(endTime));
            rs = pstmt.executeQuery();
            while (rs.next()) {
                SaleOrder order = mapRowToSaleOrder(rs);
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
    public List<SaleOrder> findByCashier(String cashier) {
        String sql = "SELECT * FROM sale_orders WHERE cashier=? ORDER BY create_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SaleOrder> orders = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, cashier);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                SaleOrder order = mapRowToSaleOrder(rs);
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

    private List<SaleItem> findItemsByOrderId(Long orderId, Connection conn) throws SQLException {
        String sql = "SELECT * FROM sale_items WHERE sale_order_id=?";
        List<SaleItem> items = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRowToSaleItem(rs));
                }
            }
        }
        return items;
    }

    private SaleOrder mapRowToSaleOrder(ResultSet rs) throws SQLException {
        SaleOrder order = new SaleOrder();
        order.setId(rs.getLong("id"));
        order.setOrderNo(rs.getString("order_no"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setDiscount(rs.getBigDecimal("discount"));
        order.setFinalAmount(rs.getBigDecimal("final_amount"));
        order.setReceivedAmount(rs.getBigDecimal("received_amount"));
        order.setChangeAmount(rs.getBigDecimal("change_amount"));
        order.setCashier(rs.getString("cashier"));
        order.setPaymentMethod(rs.getString("payment_method"));
        Timestamp createTime = rs.getTimestamp("create_time");
        if (createTime != null) {
            order.setCreateTime(createTime.toLocalDateTime());
        }
        return order;
    }

    private SaleItem mapRowToSaleItem(ResultSet rs) throws SQLException {
        SaleItem item = new SaleItem();
        item.setId(rs.getLong("id"));
        item.setSaleOrderId(rs.getLong("sale_order_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setBarcode(rs.getString("barcode"));
        item.setQuantity(rs.getInt("quantity"));
        item.setSalePrice(rs.getBigDecimal("sale_price"));
        item.setSubtotal(rs.getBigDecimal("subtotal"));
        return item;
    }
}
