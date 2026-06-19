-- VIP 付费小说配置
USE novel_platform;

ALTER TABLE t_novel ADD COLUMN is_vip TINYINT DEFAULT 0 COMMENT '是否VIP小说 0:否 1:是';

-- 设置 VIP 小说（全文付费）
UPDATE t_novel SET is_vip = 1 WHERE id IN (1, 2);

-- VIP 小说所有章节统一定价
UPDATE t_chapter SET price = 10 WHERE novel_id IN (1, 2);

-- VIP 小说前3章免费试读
UPDATE t_chapter SET price = 0 WHERE novel_id IN (1, 2) AND chapter_no <= 3;

-- 部分小说中间章节收费（非VIP但部分章节加价）
UPDATE t_chapter SET price = 5 WHERE novel_id IN (3, 4) AND chapter_no > 2;
UPDATE t_chapter SET price = 0 WHERE novel_id IN (3, 4) AND chapter_no <= 2;

-- 其他小说全部免费
UPDATE t_chapter SET price = 0 WHERE novel_id NOT IN (1, 2, 3, 4);

-- 给测试用户加书币
UPDATE t_user SET balance = 500 WHERE username = 'testuser';
UPDATE t_user SET balance = 300 WHERE username = 'admin';
