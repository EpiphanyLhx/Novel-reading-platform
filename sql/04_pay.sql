-- 付费功能
USE novel_platform;

ALTER TABLE t_chapter ADD COLUMN price INT DEFAULT 0 COMMENT '价格(书币) 0=免费';

ALTER TABLE t_user ADD COLUMN balance INT DEFAULT 100 COMMENT '书币余额';

CREATE TABLE IF NOT EXISTS t_purchase (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    chapter_id BIGINT NOT NULL,
    price INT NOT NULL COMMENT '购买价格',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_chapter (user_id, chapter_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购买记录';

-- 给部分章节设置价格
UPDATE t_chapter SET price = 10 WHERE chapter_no > 2 AND novel_id IN (1, 2);
UPDATE t_chapter SET price = 5 WHERE chapter_no = 2 AND novel_id IN (1, 2);

-- 给 testuser 加书币
UPDATE t_user SET balance = 200 WHERE username = 'testuser';
