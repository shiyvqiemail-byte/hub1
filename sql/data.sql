USE lms;

INSERT INTO lms_user (id, username, password_hash, role, credit_score)
VALUES
  (1, 'admin', '$2a$10$K2v5OHGr/oSS1DfR4awqSOIvCo8Aj.fzhXE220xCjX1q2/poC5ahC', 'ADMIN', 100),
  (2, 'reader', '$2a$10$K2v5OHGr/oSS1DfR4awqSOIvCo8Aj.fzhXE220xCjX1q2/poC5ahC', 'READER', 100),
  (3, 'low_credit_reader', '$2a$10$K2v5OHGr/oSS1DfR4awqSOIvCo8Aj.fzhXE220xCjX1q2/poC5ahC', 'READER', 50)
ON DUPLICATE KEY UPDATE
  password_hash = VALUES(password_hash),
  role = VALUES(role),
  credit_score = VALUES(credit_score);

INSERT INTO book_info (isbn, title, author, publisher, cover_url, total_stock)
VALUES
  ('9787111128069', '软件工程', 'Roger S. Pressman', '机械工业出版社', NULL, 3),
  ('9787115546081', '领域驱动设计', 'Eric Evans', '人民邮电出版社', NULL, 2)
ON DUPLICATE KEY UPDATE
  title = VALUES(title),
  author = VALUES(author),
  publisher = VALUES(publisher),
  cover_url = VALUES(cover_url),
  total_stock = VALUES(total_stock);

INSERT INTO book_item (item_id, isbn, status, version)
VALUES
  (100000000001, '9787111128069', 0, 0),
  (100000000002, '9787111128069', 0, 0),
  (100000000003, '9787111128069', 0, 0),
  (100000000004, '9787115546081', 0, 0),
  (100000000005, '9787115546081', 0, 0)
ON DUPLICATE KEY UPDATE
  isbn = VALUES(isbn),
  status = VALUES(status);
