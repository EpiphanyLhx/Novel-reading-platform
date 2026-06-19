-- 管理员账号迁移脚本
-- 固定账号: admin / 123456
-- 密码加密方式: MD5 (与现有用户系统一致)
-- MD5('123456') = e10adc3949ba59abbe56e057f20f883e

USE novel_platform;

INSERT INTO t_user (username, password, nickname, email, status, balance)
VALUES ('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', 'admin@qidian.com', 1, 999999)
ON DUPLICATE KEY UPDATE password = VALUES(password), nickname = VALUES(nickname);
