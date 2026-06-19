-- 起点中文网 小说阅读平台 数据库初始化脚本

CREATE DATABASE IF NOT EXISTS novel_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE novel_platform;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(MD5)',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 分类表
CREATE TABLE IF NOT EXISTS t_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 小说表
CREATE TABLE IF NOT EXISTS t_novel (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '小说标题',
    author_id BIGINT NOT NULL COMMENT '作者ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    cover VARCHAR(255) DEFAULT NULL COMMENT '封面URL',
    description TEXT COMMENT '简介',
    status TINYINT DEFAULT 1 COMMENT '状态 1:连载 2:完结 3:停更',
    word_count INT DEFAULT 0 COMMENT '总字数',
    rating DECIMAL(3,1) DEFAULT 0.0 COMMENT '评分',
    rating_count INT DEFAULT 0 COMMENT '评分人数',
    click_count INT DEFAULT 0 COMMENT '点击数',
    collect_count INT DEFAULT 0 COMMENT '收藏数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_author (author_id),
    INDEX idx_category (category_id),
    INDEX idx_update_time (update_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小说表';

-- 章节表
CREATE TABLE IF NOT EXISTS t_chapter (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    novel_id BIGINT NOT NULL COMMENT '小说ID',
    title VARCHAR(200) NOT NULL COMMENT '章节标题',
    content MEDIUMTEXT COMMENT '章节内容',
    chapter_no INT NOT NULL COMMENT '章节序号',
    word_count INT DEFAULT 0 COMMENT '字数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_novel_chapter (novel_id, chapter_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='章节表';

-- 书架表
CREATE TABLE IF NOT EXISTS t_bookshelf (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    novel_id BIGINT NOT NULL COMMENT '小说ID',
    add_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    INDEX idx_user (user_id),
    UNIQUE KEY uk_user_novel (user_id, novel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书架表';

-- 阅读记录表
CREATE TABLE IF NOT EXISTS t_reading_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    novel_id BIGINT NOT NULL COMMENT '小说ID',
    chapter_id BIGINT NOT NULL COMMENT '章节ID',
    position INT DEFAULT 0 COMMENT '阅读位置',
    read_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    INDEX idx_user_read (user_id, read_time),
    INDEX idx_user_novel (user_id, novel_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='阅读记录表';

-- 初始分类数据
INSERT INTO t_category (name, sort) VALUES
('玄幻', 1), ('仙侠', 2), ('都市', 3), ('历史', 4),
('科幻', 5), ('网游', 6), ('悬疑', 7), ('轻小说', 8),
('武侠', 9), ('言情', 10), ('军事', 11), ('体育', 12);

-- 测试用户 (密码: 123456)
INSERT INTO t_user (username, password, nickname, email) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', 'admin@qidian.com'),
('testuser', 'e10adc3949ba59abbe56e057f20f883e', '测试用户', 'test@qidian.com');

-- 测试小说
INSERT INTO t_novel (title, author_id, category_id, description, status, word_count, rating, rating_count, click_count) VALUES
('斗破苍穹', 1, 1, '这里是属于斗气的世界，没有花俏艳丽的魔法，有的，仅仅是繁衍到巅峰的斗气！', 2, 5200000, 9.1, 158000, 15000000),
('凡人修仙传', 1, 2, '一个普通的山村穷小子，偶然之下，跨入到一个江湖小门派，成了一名记名弟子。', 2, 7400000, 9.3, 132000, 12000000),
('都市之最强狂兵', 2, 3, '兵王回归都市，本想低调做人，奈何美女总裁非要嫁给我！', 1, 1800000, 7.8, 23000, 3200000),
('大明锦衣卫', 2, 4, '穿越大明，成为锦衣卫千户，且看主角如何周旋于朝堂与江湖之间。', 2, 3200000, 8.5, 45000, 4100000);

-- 测试章节
INSERT INTO t_chapter (novel_id, title, content, chapter_no, word_count) VALUES
(1, '第一章 陨落的天才', '这里是属于斗气的世界，没有花俏艳丽的魔法，有的，仅仅是繁衍到巅峰的斗气！\n\n"斗之力，三段！"\n\n望着测验魔石碑上面闪亮得甚至有些刺眼的五个大字，少年面无表情，唇角有着一抹自嘲，紧握的手掌，因为大力，而导致略微尖锐的指甲深深的刺进了掌心之中，带来一阵阵钻心的疼痛…\n\n"萧炎，斗之力，三段！级别：低级！"测验魔石碑之旁，一位中年男子，看了一眼碑上所显示出来的信息，语气漠然的将之公布了出来…\n\n中年男子话刚刚脱口，便是不出意外的在人头汹涌的广场上带起了一阵嘲讽的骚动。\n\n"三段？嘿嘿，果然不出我所料，这个"天才"这一年又是在原地踏步！"\n\n"哎，这废物真是把家族的脸都给丢光了。"\n\n"要不是族长是他的父亲，这种废物，早就被驱赶出家族，任其自生自灭了，哪还有机会待在家族中白吃白喝。"\n\n"唉，昔年那名闻乌坦城的天才少年，如今怎么落魄成这般模样了啊？"\n\n周围传来的不屑嘲笑以及惋惜轻叹，落在那如木桩待在原地的少年耳中，恍如一根根利刺狠狠的扎在心脏一般，让得少年呼吸微微急促。\n\n少年缓缓抬起头来，露出一张有些清秀的稚嫩脸庞，漆黑的眸子木然的在周围那些嘲讽的同龄人身上扫过，少年嘴角的自嘲，似乎变得更加苦涩了。', 1, 1500),
(1, '第二章 神秘老者', '"萧炎哥哥。"\n\n在萧炎无聊的滚下那块巨石之时，一道清脆的声音忽然响起。\n\n萧炎微微抬头，却是见到一位少女正在朝他走来，少女身着一套紫色衣裙，面容姣好，而此时，少女那对明亮的眸子正盯着少年看。\n\n萧薰儿，萧炎的堂妹，也是乌坦城三大家族之一萧家的天之骄女，十五岁便已经达到了斗者级别，这等天赋在萧家之中堪称百年难遇。\n\n"嗯。"萧炎随意的应了一声，目光继续在手中的卷轴上扫过。', 2, 800);

INSERT INTO t_chapter (novel_id, title, content, chapter_no, word_count) VALUES
(2, '第一章 山村少年', '二愣子横躺在草丛之中，嘴中叼着一根青草，细细的咀嚼着，任由那苦涩的味道在嘴中弥漫开来…\n\n他姓韩，单名一个立字，是这五里沟附近一家韩家村的人氏，因为在家中排行老三，所以从小就被村里人称呼为韩三愣子，而到现在，真名韩立反而是少有人知了。\n\n韩立眯着眼睛，望着晴朗的天空出神。\n\n再过几天，就是他十六岁的生日了，按照村里的规矩，过了十六岁，便算是成年，不能再像以前一样整日的无所事事的闲逛了，必须得担负起一定的责任来，或者跟着父辈们进山狩猎，或是留在村里种田，总之是不会再有如今的清闲日子可过了。', 1, 900),
(2, '第二章 七玄门', '韩立心中胡思乱想着，脚下的步子却没有停下，一路直奔韩家村而去。\n\n等到快要接近村口时，韩立忽然听到村内传来了一片喧哗声，似乎有什么大事发生了。\n\n韩立心中一动，加快了脚步。\n\n刚走进村口，韩立就看到村中的打谷场上，围了一大圈的人，几乎整个村子的人都来了。\n\n韩立挤进人群，却发现在人群中央的空地上，站着几位身穿锦衣的陌生人，这几人一个个神情倨傲，其中一名身材高大的壮汉，目光往四周一扫，让附近的人都感到心头一寒。', 2, 750);

INSERT INTO t_chapter (novel_id, title, content, chapter_no, word_count) VALUES
(3, '第一章 王者归来', 'Z市国际机场。\n\n一个身穿洗得发白的迷彩服的青年男子，背着一个破旧的帆布包，从出口缓缓走出。\n\n他的身材挺拔，如同一杆标枪，棱角分明的脸上带着一丝若有若无的冷峻。\n\n"五年了，终于回来了。"\n\n陈锋抬头看了看熟悉的天空，嘴角勾起一抹淡淡的笑容。\n\n五年前，他被迫离开这座城市，前往那个被称为"地狱"的地方。\n\n五年后，他带着一身超凡的本领归来，却只想低调的过完这一生。\n\n然而，刚走出机场，一辆劳斯莱斯就停在了他的面前。', 1, 850);

INSERT INTO t_chapter (novel_id, title, content, chapter_no, word_count) VALUES
(4, '第一章 穿越之初', '洪武十五年，大明应天府。\n\n薛亮睁开眼的时候，映入眼帘的是一顶青色的帐子。\n\n他愣了愣神，伸手摸了摸自己的脸，又摸了摸身下硬邦邦的床板，一时间有些恍惚。\n\n"我不是在加班吗？怎么躺到这里来了？"\n\n薛亮坐起身来，打量着周围。\n\n这是一间不算太大的屋子，木质结构的房屋，青砖铺地，墙上挂着几幅字画，窗外传来阵阵虫鸣。\n\n不对！\n\n这不是他的宿舍！\n\n薛亮猛地掀开被子，低头看了看自己的衣服——一件白色的里衣，样式古朴。', 1, 820);
