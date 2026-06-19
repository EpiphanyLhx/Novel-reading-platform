# 起点中文网 — 小说阅读平台

一个基于 **Spring Cloud 微服务 + Vue 3** 的全栈小说阅读平台，模拟起点中文网的核心功能，涵盖小说浏览、搜索、分类、章节阅读、书架管理、创作发布、书币付费阅读、AI 智能续写，以及完整的后台管理系统。

---

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 前端框架 | Vue 3 (Composition API) | 3.4+ |
| UI 组件库 | Element Plus | 2.4+ |
| 状态管理 | Pinia | 2.1+ |
| HTTP 客户端 | Axios | 1.6+ |
| 构建工具 | Vite | 5.0+ |
| 后端框架 | Spring Boot | 2.7.18 |
| 微服务架构 | Spring Cloud + Alibaba | 2021.0.9 |
| 服务发现与配置 | Nacos | 2.2.3 |
| API 网关 | Spring Cloud Gateway | — |
| ORM | MyBatis-Plus | 3.5.7 |
| 认证 | JJWT (HMAC-SHA) | 0.12.6 |
| 服务间调用 | OpenFeign + LoadBalancer | — |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | 7 (Alpine) |
| 工具库 | Hutool | 5.8.29 |
| 容器化 | Docker + Docker Compose | — |

---

## 系统架构

```
                    ┌─────────────────────────┐
                    │    Browser :3000        │
                    │  Vue 3 + Element Plus   │
                    │  Pinia + Vue Router     │
                    └───────────┬─────────────┘
                                │ /api (Vite proxy)
                    ┌───────────▼─────────────┐
                    │   novel-gateway :8080   │
                    │  Spring Cloud Gateway   │
                    │  AuthFilter (JWT 鉴权)   │
                    │  /api/user/**           │
                    │  /api/novel/**          │
                    │  /api/reading/**        │
                    └───┬───────┬───────┬─────┘
                        │       │       │  (Nacos 服务发现)
              ┌─────────▼──┐ ┌──▼───────▼──┐ ┌─▼──────────┐
              │user :8081  │ │novel :8082 │ │reading:8083│
              │ 用户服务    │ │ 小说服务    │ │ 阅读服务    │
              │ · 登录注册  │ │ · 小说 CRUD │ │ · 书架管理  │
              │ · 书币管理  │ │ · 章节管理  │ │ · 阅读记录  │
              │ · 用户列表  │ │ · 搜索分类  │ │ · 阅读历史  │
              │            │ │ · 付费购买  │ │            │
              │            │ │ · AI 续写   │ │            │
              └─────┬──────┘ └──┬────┬────┘ └──────┬──────┘
                    │           │    │              │
                    │   Feign   │    │    Feign     │
                    │ ◄─────────┘    └─────────────►│
                    │                               │
              ┌─────▼───────────────────────────────▼──┐
              │          MySQL 8.0 :3306              │
              │       novel_platform 数据库            │
              │    t_user / t_novel / t_chapter       │
              │    t_category / t_bookshelf            │
              │    t_reading_record / t_purchase       │
              └────────────────────────────────────────┘
              ┌────────────────────────────────────────┐
              │     Redis 7 :6379 (缓存)               │
              │     Nacos :8848 (注册中心/配置)         │
              └────────────────────────────────────────┘
```

---

## 项目结构

```
小说阅读平台/
├── pom.xml                              # Maven 父 POM（5 个子模块）
├── docker-compose.yml                   # MySQL + Redis + Nacos 容器编排
├── start.sh                             # 一键启动脚本
├── stop.sh                              # 一键停止脚本
├── DESIGN-spotify.md                    # Spotify 深色主题设计文档
│
├── sql/                                 # 数据库脚本（7 个）
│   ├── 01_schema.sql                    # 建表 DDL + 初始种子数据
│   ├── 02_data.sql                      # 28 本小说模拟数据
│   ├── 03_chapters.sql                  # 补充章节数据
│   ├── 04_pay.sql                       # 付费章节配置
│   ├── 05_vip.sql                       # VIP 小说标记
│   ├── 06_admin.sql                     # 管理员账号迁移
│   └── 06_covers.sql                    # 小说封面路径
│
├── novel-common/                        # 公共模块（共享库）
│   ├── entity/                          # 7 个实体类
│   ├── dto/                             # 8 个 DTO
│   ├── constant/                        # 认证常量、小说状态枚举
│   ├── exception/                       # 业务异常 + 全局异常处理
│   ├── utils/                           # JWT 工具、用户上下文
│   └── config/                          # MyBatis-Plus、Redis、自动填充
│
├── novel-gateway/                       # API 网关（8080）
│   └── filter/AuthFilter.java           # JWT 全局认证 + CORS 过滤器
│
├── novel-service-user/                  # 用户微服务（8081）
│   ├── controller/UserController        # 登录 / 注册 / 资料 / 用户列表
│   ├── service/UserServiceImpl          # MD5 密码 + JWT 签发 + 书币扣减
│   └── mapper/UserMapper
│
├── novel-service-novel/                 # 小说微服务（8082）
│   ├── controller/
│   │   ├── NovelController              # 17 个 REST 接口
│   │   └── AIController                 # AI 续写接口
│   ├── service/
│   │   ├── NovelServiceImpl             # 付费购买 + 文件解析 + 管理功能
│   │   └── AIServiceImpl                # LLM API 调用（OpenAI 兼容）
│   ├── dto/                             # AI 请求/响应 DTO
│   ├── feign/UserFeignClient            # Feign 调用用户服务
│   └── mapper/                          # Novel / Chapter / Category / Purchase
│
├── novel-service-reading/               # 阅读微服务（8083）
│   ├── controller/ReadingController     # 书架 / 阅读记录 / 历史
│   ├── feign/NovelFeignClient           # Feign 调用小说服务
│   └── mapper/                          # Bookshelf / ReadingRecord
│
└── frontend/                            # Vue 3 前端（3000）
    ├── src/
    │   ├── views/                       # 16 个页面组件
    │   ├── views/admin/                 # 5 个管理员页面
    │   ├── components/                  # 通用组件（含 AI 续写面板）
    │   ├── api/                         # 5 个 API 模块
    │   ├── stores/                      # 2 个 Pinia Store
    │   ├── assets/                      # 静态资源 + Spotify 主题
    │   └── router/index.js              # 17 条路由
    └── vite.config.js                   # Vite 代理配置
```

---

## 核心功能

### 读者端

| 功能 | 说明 |
|------|------|
| **首页推荐** | 最近更新小说网格展示 + 继续阅读快捷入口 |
| **分类浏览** | 12 个分类（玄幻 / 仙侠 / 都市 / 历史 / 科幻 / 网游 / 悬疑 / 轻小说 / 武侠 / 言情 / 军事 / 体育） |
| **全文搜索** | 按小说标题模糊搜索 |
| **小说详情** | 封面、作者、评分、简介、统计、章节目录 |
| **章节阅读** | 段落排版 + 4 种阅读主题（夜间黑 / 默认白 / 护眼绿 / 羊皮纸）+ 自动保存进度 |
| **AI 智能续写** | 阅读章节后一键触发 AI 续写，支持自定义 LLM 模型和风格提示词 |
| **付费阅读** | VIP 小说前 3 章免费试读，后续章节书币购买；部分非 VIP 小说中间章节付费 |
| **书架管理** | 加入 / 移除书架，显示最后阅读章节 |
| **阅读历史** | 按时间倒序展示阅读记录 |
| **个人中心** | 编辑资料（昵称 / 邮箱 / 密码）+ 统计数据 |

### 作者端

| 功能 | 说明 |
|------|------|
| **创作中心** | 查看所有作品，含章节 / 字数 / 点击 / 收藏统计 |
| **创建小说** | 标题、分类、封面 URL、简介 |
| **章节管理** | 新增 / 编辑 / 删除章节，自动编号和字数统计 |
| **文件导入** | 支持上传 `.txt` / `.docx` 文件自动解析章节内容 |
| **富文本编辑** | contenteditable 富文本编辑器 |

### 管理端

| 功能 | 说明 |
|------|------|
| **独立登录** | 固定账号 admin / admin，独立 localStorage 存储 |
| **数据概览** | 小说总数、章节总数、用户总数统计卡片 |
| **小说管理** | 分页列表 + 搜索 + 级联删除（小说 → 章节 → 购买记录） |
| **用户管理** | 用户分页列表 + 详情弹窗 |
| **安全退出** | 确认对话框退出 |

---

## 数据库设计

### 核心表关系

```
t_user ──┬── t_novel (author_id)        ── t_chapter (novel_id)
         │                                      │
         ├── t_bookshelf (user_id)               │
         ├── t_reading_record (user_id)          │
         └── t_purchase (user_id)  ──────────────┘ (chapter_id)

t_novel ──── t_category (category_id)
```

### 付费机制

- 小说 `is_vip` 标记是否为 VIP 小说
- 章节 `price` 字段（0 = 免费，> 0 = 付费书币价格）
- 用户 `balance` 书币余额（注册赠送 100）
- 购买记录 `t_purchase` 防重复购买

---

## API 一览

### 网关白名单（无需登录）

| 方法 | 端点 | 说明 |
|------|------|------|
| POST | `/api/user/login` | 用户登录 |
| POST | `/api/user/register` | 用户注册 |
| GET | `/api/novel/home` | 首页小说列表 |
| GET | `/api/novel/categories` | 分类列表 |
| GET | `/api/novel/category/{id}` | 按分类浏览 |
| GET | `/api/novel/detail/{id}` | 小说详情 |
| GET | `/api/novel/chapters/{novelId}` | 章节列表 |
| GET | `/api/novel/chapter/{novelId}/{chapterId}` | 章节内容 |
| GET | `/api/novel/search` | 模糊搜索 |

### 需登录接口（部分）

| 方法 | 端点 | 说明 |
|------|------|------|
| GET | `/api/user/profile` | 获取个人资料 |
| PUT | `/api/user/profile` | 更新个人资料 |
| GET | `/api/reading/bookshelf` | 书架列表 |
| POST | `/api/reading/bookshelf/add/{novelId}` | 加入书架 |
| DELETE | `/api/reading/bookshelf/remove/{novelId}` | 移出书架 |
| GET | `/api/reading/history` | 阅读历史 |
| POST | `/api/reading/record` | 保存阅读记录 |
| GET | `/api/novel/my` | 我的作品 |
| POST | `/api/novel/create` | 创建小说 |
| POST | `/api/novel/chapter/add` | 新增章节 |
| PUT | `/api/novel/chapter/update` | 修改章节 |
| DELETE | `/api/novel/chapter/{id}` | 删除章节 |
| POST | `/api/novel/chapter/purchase` | 购买章节 |
| POST | `/api/novel/ai/continue` | AI 续写章节 |
| POST | `/api/novel/ai/test` | 测试 AI 连接 |
| DELETE | `/api/novel/{id}` | 删除小说（管理员） |
| GET | `/api/user/list` | 用户列表（管理员） |
| GET | `/api/novel/admin/stats` | 统计数据（管理员） |

---

## 快速启动

### 前置条件

- Java 8+
- Maven 3.6+
- Node.js 16+
- Docker & Docker Compose

### 一键启动

```bash
./start.sh
```

脚本自动完成以下步骤：

1. 环境检查（Java / Maven / Node / npm / Docker）
2. Docker Compose 启动 MySQL + Redis + Nacos
3. `npm install` 安装前端依赖
4. `mvn clean package -DskipTests` 构建后端
5. 依次启动 4 个微服务（user → novel → reading → gateway）
6. 启动前端 Vite Dev Server
7. 健康检查

### 手动启动

```bash
# 1. 启动基础设施
docker-compose up -d

# 2. 构建后端
mvn clean package -DskipTests

# 3. 按顺序启动微服务
java -jar novel-service-user/target/*.jar &
java -jar novel-service-novel/target/*.jar &
java -jar novel-service-reading/target/*.jar &
java -jar novel-gateway/target/*.jar &

# 4. 启动前端
cd frontend && npm install && npm run dev
```

### 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端首页 | `http://localhost:3000` | 主站 |
| 管理后台 | `http://localhost:3000/admin/login` | admin / admin |
| API 网关 | `http://localhost:8080` | 统一入口 |
| Nacos 控制台 | `http://localhost:8848/nacos` | nacos / nacos |

### 停止服务

```bash
./stop.sh
```

---

## 关键实现细节

### 1. JWT 无状态认证

**网关层** `AuthFilter`：白名单直接放行，非白名单解析 Bearer Token 后将用户信息注入下游请求头。

```java
// 白名单路径放行
for (String white : WHITE_LIST) {
    if (path.startsWith(white)) return chain.filter(exchange);
}
// 解析 JWT，将 userId / username 注入请求头
Claims claims = JwtUtils.parseToken(token);
ServerHttpRequest mutated = request.mutate()
    .header("X-User-Id", String.valueOf(claims.get("userId")))
    .header("X-Username", String.valueOf(claims.get("username")))
    .build();
```

**服务层** `UserServiceImpl`：MD5 密码校验 + JWT 签发。

```java
public UserVO login(LoginDTO dto) {
    User user = getOne(new LambdaQueryWrapper<User>()
        .eq(User::getUsername, dto.getUsername()));
    if (!SecureUtil.md5(dto.getPassword()).equals(user.getPassword())) {
        throw new BizException(401, "用户名或密码错误");
    }
    return buildVO(user); // VO 包含 JWT Token
}
```

### 2. AI 智能续写

`AIServiceImpl` 对接 OpenAI 兼容的 LLM API，支持 DeepSeek、通义千问、智谱 GLM 等模型。

前端 `AIContinuePanel.vue` 和 `AISettingsPanel.vue` 提供：

- 可自定义 API 端点、模型名称、API Key
- 风格提示词模板（原汁原味 / 幽默风趣 / 文艺唯美 / 自定义）
- 续写字数控制（500 ~ 5000 字）
- 流式输出 / 普通输出模式
- AES 加密存储 API Key（`crypto.js`）
- 续写结果展示与一键复制

```java
// AIServiceImpl 核心逻辑
public AIContinueResponse continueNovel(AIContinueRequest request) {
    // 1. 获取源章节内容作为上下文
    // 2. 构建 Prompt（系统提示 + 风格描述 + 前文内容）
    // 3. 调用 OpenAI 兼容 API
    // 4. 解析响应并返回续写内容
}
```

### 3. 付费阅读流程

`NovelServiceImpl.purchaseChapter()`:

1. 检查章节价格（免费章节拒绝购买）
2. 检查是否已购买（防重复）
3. Feign 调用用户服务扣书币
4. 写入购买记录

`NovelServiceImpl.getChapterContent()`:

```java
// 付费章节检查购买状态，未购买不返回内容
if (!purchased) {
    dto.setContent(null);
}
```

### 4. 微服务间 Feign 调用

```java
// novel-service-novel 调用 user 服务
@FeignClient("novel-service-user")
public interface UserFeignClient {
    @PostMapping("/api/user/balance/deduct")
    Result<?> deductBalance(@RequestParam Long userId,
                            @RequestParam Integer amount);
}

// novel-service-reading 调用 novel 服务
@FeignClient("novel-service-novel")
public interface NovelFeignClient {
    @GetMapping("/api/novel/detail/{id}")
    Result<NovelDTO> getNovelDetail(@PathVariable Long id);
}
```

### 5. 小说删除级联处理

```java
public void deleteNovel(Long novelId) {
    // 1. 查所有章节 → 删除购买记录
    List<Chapter> chapters = chapterMapper.selectList(...);
    for (Chapter c : chapters) {
        purchaseMapper.delete(byChapterId(c.getId()));
    }
    // 2. 删除所有章节
    chapterMapper.delete(byNovelId(novelId));
    // 3. 删除小说
    this.removeById(novelId);
}
```

### 6. 阅读主题切换

```js
// ChapterRead.vue — 4 种主题，CSS 变量驱动，localStorage 持久化
const themes = {
  night:  { bg: '#1a1a2e', text: '#d0d0d0' },
  light:  { bg: '#ffffff', text: '#333333' },
  green:  { bg: '#e8f5e9', text: '#2e7d32' },
  sepia:  { bg: '#f5e6d3', text: '#5d4037' }
}
function setTheme(name) {
  const t = themes[name]
  document.documentElement.style.setProperty('--reader-bg', t.bg)
  document.documentElement.style.setProperty('--reader-text', t.text)
  localStorage.setItem('readerTheme', name)
}
```

### 7. .docx 文件解析

```java
// NovelController — ZIP 解压提取 word/document.xml，解析 <w:p> 段落
private String extractDocx(InputStream in) {
    ZipInputStream zis = new ZipInputStream(new BufferedInputStream(in));
    // 查找 word/document.xml
    // 解析 XML: <w:p> → <w:t> 提取文本
    // 去重换行、trim
}
```

### 8. 前端双端认证

用户端和管理端使用**独立的 localStorage key**：

- 用户端：`token` + `user`
- 管理端：`adminToken` + `adminUser`

对应两套 Pinia Store 和 axios 实例，互不干扰。

### 9. 路由守卫

```js
router.beforeEach((to, from, next) => {
  // 管理端：检查 adminToken
  if (to.meta.adminAuth && !localStorage.getItem('adminToken')) {
    next('/admin/login'); return
  }
  // 用户端：检查 token
  if (to.meta.auth && !localStorage.getItem('token')) {
    next('/login'); return
  }
  next()
})
```

---

## 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin | 后台管理 |
| 作者 | author1 | 123456 | 有已发布作品 |
| 读者 | reader1 | 123456 | 100 书币余额 |

更多测试用户见 `sql/02_data.sql`。

---

## 许可证

本项目仅供学习交流使用。
