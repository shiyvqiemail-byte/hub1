CREATE DATABASE IF NOT EXISTS lms
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE lms;

CREATE TABLE IF NOT EXISTS lms_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(64) NOT NULL COMMENT '用户名',
  password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希',
  role VARCHAR(20) NOT NULL COMMENT '角色：ADMIN-管理员，READER-读者',
  credit_score INT NOT NULL DEFAULT 100 COMMENT '信用分，低于60禁止借阅',
  created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  UNIQUE KEY uk_user_username (username),
  KEY idx_user_role (role),
  CONSTRAINT chk_user_credit_score CHECK (credit_score BETWEEN 0 AND 100),
  CONSTRAINT chk_user_role CHECK (role IN ('ADMIN', 'READER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS book_info (
  isbn VARCHAR(20) PRIMARY KEY COMMENT 'ISBN，图书SPU主键',
  title VARCHAR(255) NOT NULL COMMENT '书名',
  author VARCHAR(128) NOT NULL COMMENT '作者',
  publisher VARCHAR(128) NOT NULL COMMENT '出版社',
  cover_url VARCHAR(512) NULL COMMENT '封面URL',
  total_stock INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '馆藏总库存',
  KEY idx_book_info_title (title),
  KEY idx_book_info_author (author)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='图书SPU信息表';

CREATE TABLE IF NOT EXISTS book_item (
  item_id BIGINT PRIMARY KEY COMMENT '馆内唯一条码/物理书ID',
  isbn VARCHAR(20) NOT NULL COMMENT 'ISBN，关联图书SPU',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-在馆，1-已借出，2-维修中，3-遗失',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  KEY idx_book_item_isbn (isbn),
  KEY idx_book_item_isbn_status (isbn, status),
  CONSTRAINT fk_book_item_isbn FOREIGN KEY (isbn) REFERENCES book_info(isbn),
  CONSTRAINT chk_book_item_status CHECK (status IN (0, 1, 2, 3))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='图书SKU/物理书表';

CREATE TABLE IF NOT EXISTS borrow_record (
  record_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '借阅记录ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  item_id BIGINT NOT NULL COMMENT '物理书ID',
  borrow_time DATETIME(3) NOT NULL COMMENT '借阅时间',
  due_time DATETIME(3) NOT NULL COMMENT '应还时间',
  return_time DATETIME(3) NULL COMMENT '归还时间',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-借阅中，1-已归还，2-已逾期',
  KEY idx_borrow_record_user_id (user_id),
  KEY idx_borrow_record_item_id (item_id),
  KEY idx_borrow_record_user_status (user_id, status),
  CONSTRAINT fk_borrow_record_user FOREIGN KEY (user_id) REFERENCES lms_user(id),
  CONSTRAINT fk_borrow_record_item FOREIGN KEY (item_id) REFERENCES book_item(item_id),
  CONSTRAINT chk_borrow_record_status CHECK (status IN (0, 1, 2))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='借阅记录表';
