-- =====================================================================
-- V1: Khởi tạo toàn bộ schema StockMate (MySQL 8+, utf8mb4)
-- Tên bảng và cột tuân theo PhysicalNamingStrategyStandardImpl (camelCase)
-- =====================================================================

-- 1. Phân quyền & Người dùng
CREATE TABLE Permission (
    name        VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT pk_permission PRIMARY KEY (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Role (
    name        VARCHAR(20) NOT NULL,
    description TEXT,
    CONSTRAINT pk_role PRIMARY KEY (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Role_Permission (
    role_name       VARCHAR(20)  NOT NULL,
    permission_name VARCHAR(255) NOT NULL,
    CONSTRAINT pk_role_permission PRIMARY KEY (role_name, permission_name),
    CONSTRAINT fk_role_permission_role FOREIGN KEY (role_name) REFERENCES Role (name),
    CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_name) REFERENCES Permission (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `User` (
    userID     VARCHAR(255) NOT NULL,
    username   VARCHAR(255) NOT NULL,
    password   VARCHAR(255),
    image      VARCHAR(255),
    createDate DATE,
    updateDate DATE,
    roleName   VARCHAR(20),
    status     VARCHAR(20),
    managerID  VARCHAR(255),
    CONSTRAINT pk_user PRIMARY KEY (userID),
    CONSTRAINT uk_user_username UNIQUE (username),
    CONSTRAINT fk_user_role FOREIGN KEY (roleName) REFERENCES Role (name),
    CONSTRAINT fk_user_manager FOREIGN KEY (managerID) REFERENCES `User` (userID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Khách hàng
CREATE TABLE Customer (
    customerID   VARCHAR(255) NOT NULL,
    customerName VARCHAR(255) NOT NULL,
    description  TEXT,
    createDate   DATE,
    updateDate   DATE,
    CONSTRAINT pk_customer PRIMARY KEY (customerID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Sản phẩm hoàn thiện (FinishProduct)
CREATE TABLE FinishProduct (
    fgID              VARCHAR(255)   NOT NULL,
    code              VARCHAR(50)    NOT NULL,
    name              VARCHAR(255)   NOT NULL,
    description       TEXT,
    image             VARCHAR(255),
    variant           VARCHAR(255),
    color             VARCHAR(255),
    varnishType       VARCHAR(255),
    length            DECIMAL(10, 2),
    width             DECIMAL(10, 2),
    height            DECIMAL(10, 2),
    packagingQuantity INT,
    packagingNote     VARCHAR(255),
    unit              VARCHAR(20),
    status            VARCHAR(20),
    createDate        DATE,
    updateDate        DATE,
    CONSTRAINT pk_finish_product PRIMARY KEY (fgID),
    CONSTRAINT uk_finish_product_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Vật tư / Nguyên vật liệu (RawMaterial)
CREATE TABLE RawMaterial (
    rmID          VARCHAR(255)   NOT NULL,
    code          VARCHAR(50)    NOT NULL,
    name          VARCHAR(255)   NOT NULL,
    description   TEXT,
    image         VARCHAR(255),
    type          VARCHAR(20),
    category      VARCHAR(50),
    mdfResource   VARCHAR(255),
    mica          VARCHAR(255),
    dimensionType VARCHAR(20),
    length        DECIMAL(10, 2),
    width         DECIMAL(10, 2),
    height        DECIMAL(10, 2),
    thickness     DECIMAL(8, 2),
    unit          VARCHAR(20),
    status        VARCHAR(20),
    createDate    DATE,
    updateDate    DATE,
    CONSTRAINT pk_raw_material PRIMARY KEY (rmID),
    CONSTRAINT uk_raw_material_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Định mức sản phẩm & Định mức vật tư (BOM 1-1 với FinishProduct)
CREATE TABLE BOMHeader (
    headerID   INT          NOT NULL AUTO_INCREMENT,
    fgID       VARCHAR(255) NOT NULL,
    note       TEXT,
    createDate DATE,
    updateDate DATE,
    CONSTRAINT pk_bom_header PRIMARY KEY (headerID),
    CONSTRAINT uk_bom_header_fgid UNIQUE (fgID),
    CONSTRAINT fk_bom_header_finish_product FOREIGN KEY (fgID) REFERENCES FinishProduct (fgID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE BOMItem (
    itemID       INT            NOT NULL AUTO_INCREMENT,
    headerID     INT,
    materialType VARCHAR(30),
    rmID         VARCHAR(255),
    quantity     DECIMAL(15, 4) NOT NULL,
    unit         VARCHAR(255),
    note         VARCHAR(255),
    CONSTRAINT pk_bom_item PRIMARY KEY (itemID),
    CONSTRAINT fk_bom_item_header FOREIGN KEY (headerID) REFERENCES BOMHeader (headerID),
    CONSTRAINT fk_bom_item_raw_material FOREIGN KEY (rmID) REFERENCES RawMaterial (rmID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Đơn hàng (Orders & OrderItem)
CREATE TABLE Orders (
    orderID    VARCHAR(255) NOT NULL,
    createDate DATE,
    updateDate DATE,
    code       VARCHAR(255),
    `user`     VARCHAR(255),
    customerID VARCHAR(255),
    status     VARCHAR(20),
    CONSTRAINT pk_orders PRIMARY KEY (orderID),
    CONSTRAINT fk_orders_user FOREIGN KEY (`user`) REFERENCES `User` (userID),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customerID) REFERENCES Customer (customerID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE OrderItem (
    itemID   INT          NOT NULL AUTO_INCREMENT,
    orderID  VARCHAR(255),
    quantity INT          NOT NULL,
    fgID     VARCHAR(255),
    CONSTRAINT pk_order_item PRIMARY KEY (itemID),
    CONSTRAINT fk_order_item_order FOREIGN KEY (orderID) REFERENCES Orders (orderID),
    CONSTRAINT fk_order_item_finish_product FOREIGN KEY (fgID) REFERENCES FinishProduct (fgID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Tồn kho & Lịch sử nhập/xuất kho (Stock & StockItem)
CREATE TABLE Stock (
    stockID   INT            NOT NULL AUTO_INCREMENT,
    stockName VARCHAR(255),
    image     VARCHAR(255),
    rmID      VARCHAR(255),
    fgID      VARCHAR(255),
    quantity  DECIMAL(15, 4) NOT NULL DEFAULT 0.0000,
    unit      VARCHAR(255),
    status    VARCHAR(20),
    CONSTRAINT pk_stock PRIMARY KEY (stockID),
    CONSTRAINT fk_stock_raw_material FOREIGN KEY (rmID) REFERENCES RawMaterial (rmID),
    CONSTRAINT fk_stock_finish_product FOREIGN KEY (fgID) REFERENCES FinishProduct (fgID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE StockItem (
    stockItemID BIGINT         NOT NULL AUTO_INCREMENT,
    stockID     INT,
    rmID        VARCHAR(255),
    fgID        VARCHAR(255),
    quantity    DECIMAL(15, 4) NOT NULL,
    type        VARCHAR(10),
    createDate  DATE,
    updateDate  DATE,
    note        VARCHAR(255),
    `user`      VARCHAR(255),
    CONSTRAINT pk_stock_item PRIMARY KEY (stockItemID),
    CONSTRAINT fk_stock_item_stock FOREIGN KEY (stockID) REFERENCES Stock (stockID),
    CONSTRAINT fk_stock_item_raw_material FOREIGN KEY (rmID) REFERENCES RawMaterial (rmID),
    CONSTRAINT fk_stock_item_finish_product FOREIGN KEY (fgID) REFERENCES FinishProduct (fgID),
    CONSTRAINT fk_stock_item_user FOREIGN KEY (`user`) REFERENCES `User` (userID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Thiếu hụt vật tư & Yêu cầu mua/cấp vật tư (Shortage & Requisition)
CREATE TABLE Shortage (
    shortageID         INT            NOT NULL AUTO_INCREMENT,
    orderID            VARCHAR(255),
    materialType       VARCHAR(30),
    rmID               VARCHAR(255),
    requiredQuantity   DECIMAL(15, 4) NOT NULL,
    availableQuantity  DECIMAL(15, 4) NOT NULL,
    shortageQuantity   DECIMAL(15, 4) NOT NULL,
    shortagePercentage DECIMAL(5, 2),
    unit               VARCHAR(255),
    note               TEXT,
    createDate         DATE           NOT NULL,
    updateDate         DATE,
    CONSTRAINT pk_shortage PRIMARY KEY (shortageID),
    CONSTRAINT fk_shortage_order FOREIGN KEY (orderID) REFERENCES Orders (orderID),
    CONSTRAINT fk_shortage_raw_material FOREIGN KEY (rmID) REFERENCES RawMaterial (rmID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE Requisition (
    requisitionID VARCHAR(255)   NOT NULL,
    type          VARCHAR(30),
    quantity      DECIMAL(15, 4),
    unit          VARCHAR(255),
    createDate    DATE,
    updateDate    DATE,
    note          TEXT,
    `user`        VARCHAR(255),
    materialID    VARCHAR(255),
    orderID       VARCHAR(255),
    shortage      INT,
    CONSTRAINT pk_requisition PRIMARY KEY (requisitionID),
    CONSTRAINT fk_requisition_user FOREIGN KEY (`user`) REFERENCES `User` (userID),
    CONSTRAINT fk_requisition_order FOREIGN KEY (orderID) REFERENCES Orders (orderID),
    CONSTRAINT fk_requisition_shortage FOREIGN KEY (shortage) REFERENCES Shortage (shortageID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
