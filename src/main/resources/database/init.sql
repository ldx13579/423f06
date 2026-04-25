-- ===============================================
-- 超市管理系统数据库初始化脚本
-- 数据库：supermarket
-- 创建日期：2026-04-25
-- ===============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS supermarket DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE supermarket;

-- ===============================================
-- 商品表
-- ===============================================
DROP TABLE IF EXISTS products;
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '商品名称',
    barcode VARCHAR(50) NOT NULL UNIQUE COMMENT '商品条码',
    category VARCHAR(50) COMMENT '分类',
    purchase_price DECIMAL(10, 2) NOT NULL COMMENT '进价',
    sale_price DECIMAL(10, 2) NOT NULL COMMENT '售价',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存量',
    min_stock INT NOT NULL DEFAULT 10 COMMENT '最低库存预警线',
    expiration_date DATE COMMENT '保质期',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_barcode (barcode),
    INDEX idx_category (category),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ===============================================
-- 供应商表
-- ===============================================
DROP TABLE IF EXISTS suppliers;
CREATE TABLE suppliers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    contact_person VARCHAR(50) COMMENT '联系人',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(200) COMMENT '地址',
    supply_category VARCHAR(100) COMMENT '供应品类',
    cooperation_record TEXT COMMENT '合作记录',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- ===============================================
-- 采购订单主表
-- ===============================================
DROP TABLE IF EXISTS purchase_orders;
CREATE TABLE purchase_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(30) NOT NULL UNIQUE COMMENT '采购单号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    supplier_name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    total_amount DECIMAL(12, 2) NOT NULL COMMENT '总金额',
    operator VARCHAR(50) COMMENT '操作员',
    remark TEXT COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_no (order_no),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单表';

-- ===============================================
-- 采购订单明细表
-- ===============================================
DROP TABLE IF EXISTS purchase_items;
CREATE TABLE purchase_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    purchase_order_id BIGINT NOT NULL COMMENT '采购订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    barcode VARCHAR(50) NOT NULL COMMENT '商品条码',
    quantity INT NOT NULL COMMENT '数量',
    purchase_price DECIMAL(10, 2) NOT NULL COMMENT '进价',
    subtotal DECIMAL(12, 2) NOT NULL COMMENT '小计',
    INDEX idx_purchase_order_id (purchase_order_id),
    INDEX idx_product_id (product_id),
    FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单明细表';

-- ===============================================
-- 销售订单主表
-- ===============================================
DROP TABLE IF EXISTS sale_orders;
CREATE TABLE sale_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(30) NOT NULL UNIQUE COMMENT '销售单号',
    total_amount DECIMAL(12, 2) NOT NULL COMMENT '原价总金额',
    discount DECIMAL(12, 2) DEFAULT 0 COMMENT '优惠金额',
    final_amount DECIMAL(12, 2) NOT NULL COMMENT '实收金额',
    received_amount DECIMAL(12, 2) COMMENT '收到金额',
    change_amount DECIMAL(12, 2) COMMENT '找零',
    cashier VARCHAR(50) COMMENT '收银员',
    payment_method VARCHAR(20) COMMENT '支付方式',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_no (order_no),
    INDEX idx_cashier (cashier),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单表';

-- ===============================================
-- 销售订单明细表
-- ===============================================
DROP TABLE IF EXISTS sale_items;
CREATE TABLE sale_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sale_order_id BIGINT NOT NULL COMMENT '销售订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    barcode VARCHAR(50) NOT NULL COMMENT '商品条码',
    quantity INT NOT NULL COMMENT '数量',
    sale_price DECIMAL(10, 2) NOT NULL COMMENT '售价',
    subtotal DECIMAL(12, 2) NOT NULL COMMENT '小计',
    INDEX idx_sale_order_id (sale_order_id),
    INDEX idx_product_id (product_id),
    FOREIGN KEY (sale_order_id) REFERENCES sale_orders(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单明细表';

-- ===============================================
-- 插入示例数据
-- ===============================================

-- 插入示例供应商
INSERT INTO suppliers (name, contact_person, phone, email, address, supply_category) VALUES
('农夫山泉供应商', '张经理', '13800138001', 'supplier1@example.com', '杭州市西湖区', '饮料类'),
('统一食品供应商', '李经理', '13800138002', 'supplier2@example.com', '上海市浦东新区', '食品类'),
('宝洁日化供应商', '王经理', '13800138003', 'supplier3@example.com', '广州市天河区', '日化类'),
('新鲜蔬果供应商', '赵经理', '13800138004', 'supplier4@example.com', '深圳市南山区', '生鲜类');

-- 插入示例商品
INSERT INTO products (name, barcode, category, purchase_price, sale_price, stock, min_stock, expiration_date) VALUES
('农夫山泉矿泉水550ml', '6921168509256', '饮料', 1.50, 2.00, 100, 20, '2027-01-01'),
('康师傅红烧牛肉面', '6920459912345', '食品', 3.50, 5.00, 80, 15, '2026-12-31'),
('可口可乐330ml', '6901939621101', '饮料', 2.00, 3.00, 5, 20, '2026-10-15'),
('海飞丝洗发水400ml', '6903148045123', '日化', 25.00, 39.90, 25, 10, '2027-06-30'),
('苹果(红富士)', '6920123456789', '生鲜', 5.00, 8.80, 30, 15, '2026-05-01'),
('牛奶纯牛奶250ml', '6922507000123', '饮料', 2.50, 3.50, 50, 20, '2026-04-30'),
('奥利奥饼干', '6901668002478', '食品', 8.00, 12.00, 40, 10, '2026-11-20'),
('舒肤佳香皂', '6920459956789', '日化', 3.00, 5.00, 60, 15, '2027-03-15'),
('香蕉', '6920123456796', '生鲜', 3.00, 5.50, 8, 10, '2026-04-28'),
('橙汁饮料1L', '6921168509263', '饮料', 4.00, 6.00, 0, 10, '2026-09-10');

-- 显示创建结果
SELECT '数据库初始化完成！' AS message;
SELECT CONCAT('商品数量: ', COUNT(*)) AS products_count FROM products;
SELECT CONCAT('供应商数量: ', COUNT(*)) AS suppliers_count FROM suppliers;
