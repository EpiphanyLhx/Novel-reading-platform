<p align="center">
  <h1 align="center">📚 Novel Reading Platform</h1>
  <p align="center">
    一个基于 <b>Spring Cloud 微服务 + Vue 3</b> 的全栈小说阅读平台
  </p>
  <p align="center">
    <img src="https://img.shields.io/badge/Java-8+-orange?logo=openjdk&logoColor=white" alt="Java">
    <img src="https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen?logo=springboot&logoColor=white" alt="Spring Boot">
    <img src="https://img.shields.io/badge/Spring%20Cloud-2021.0.9-6DB33F?logo=spring&logoColor=white" alt="Spring Cloud">
    <img src="https://img.shields.io/badge/Vue-3.4+-4FC08D?logo=vuedotjs&logoColor=white" alt="Vue 3">
    <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white" alt="MySQL">
    <img src="https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white" alt="Redis">
    <img src="https://img.shields.io/badge/Docker-🐳-2496ED?logo=docker&logoColor=white" alt="Docker">
    <img src="https://img.shields.io/badge/License-MIT-yellow" alt="License">
  </p>
</p>

---

## ✨ 项目简介

模拟起点中文网核心功能的全栈项目，涵盖小说浏览、搜索、分类、章节阅读、书架管理、创作发布、付费阅读、**AI 智能续写**，以及完整的后台管理系统。

> 🎯 适合 Spring Cloud / Vue 3 学习者作为实战参考项目。

---

## 🏗️ 系统架构

```
                    ┌─────────────────────────────────┐
                    │        Browser  :3000           │
                    │   Vue 3  +  Element Plus        │
                    │   Pinia  +  Vue Router           │
                    └───────────────┬─────────────────┘
                                    │  /api  (Vite Proxy)
                    ┌───────────────▼─────────────────┐
                    │     Gateway  :8080              │
                    │  Spring Cloud Gateway           │
                    │  AuthFilter  (JWT 鉴权)          │
                    │  CORS  +  路由转发               │
                    └───────┬───────┬───────┬─────────┘
                            │       │       │
              ┌─────────────▼─┐ ┌───▼───────▼───┐ ┌───▼────────────┐
              │  User  :8081  │ │ Novel  :8082 │ │ Reading  :8083 │
              │  ──────────── │ │ ──────────── │ │ ────────────── │
              │  · 登录注册   │ │ · 小说 CRUD  │ │ · 书架管理     │
              │  · 书币管理   │ │ · 章节管理   │ │ · 阅读记录     │
              │  · 用户列表   │ │ · 搜索分类   │ │ · 阅读历史     │
              │               │ │ · 付费购买   │ │                │
              │               │ │ · AI 续写    │ │                │
              └───────┬───────┘ └──┬────┬──────┘ └───────┬────────┘
                      │            │    │                │
                      │   Feign    │    │     Feign      │
                      │ ◄──────────┘    └───────────────►│
                      │                                  │
              ┌───────▼──────────────────────────────────▼──┐
              │            MySQL 8.0  :3306                │
              │         novel_platform 数据库               │
              └────────────────────────────────────────────┘
              ┌────────────────────────────────────────────┐
              │       Redis 7  :6379    缓存               │
              │       Nacos  :8848      注册中心 / 配置     │
              └────────────────────────────────────────────┘
```

---

## 🛠️ 技术栈

| 层级 | 技术 | 版本 |
|:---:|------|------|
| 🖥️ 前端框架 | Vue 3 (Composition API) | `3.4+` |
| 🎨 UI 组件库 | Element Plus | `2.4+` |
| 📦 状态管理 | Pinia | `2.1+` |
| 🌐 HTTP 客户端 | Axios | `1.6+` |
| ⚡ 构建工具 | Vite | `5.0+` |
| ☕ 后端框架 | Spring Boot | `2.7.18` |
| ☁️ 微服务 | Spring Cloud + Alibaba | `2021.0.9` |
| 🔍 服务发现 | Nacos | `2.2.3` |
| 🚪 API 网关 | Spring Cloud Gateway | — |
| 💾 ORM | MyBatis-Plus | `3.5.7` |
| 🔐 认证 | JJWT (HMAC-SHA) | `0.12.6` |
| 🔗 服务调用 | OpenFeign + LoadBalancer | — |
| 🗄️ 数据库 | MySQL | `8.0` |
| ⚡ 缓存 | Redis | `7 (Alpine)` |
| 🧰 工具库 | Hutool | `5.8.29` |
| 🐳 容器化 | Docker + Docker Compose | — |

---

## 📂 项目结构

```
Novel-reading-platform/
│
├── 📄 pom.xml                          # Maven 父 POM
├── 🐳 docker-compose.yml               # 基础设施容器编排
├── 🚀 start.sh                         # 一键启动脚本
├── 🛑 stop.sh                          # 一键停止脚本
│
├── 🗄️  sql/                            # 数据库脚本
│   ├── 01_schema.sql                   # 建表 DDL + 种子数据
│   ├── 02_data.sql                     # 小说模拟数据
│   ├── 03_chapters.sql                 # 章节数据
│   ├── 04_pay.sql                      # 付费章节配置
│   ├── 05_vip.sql                      # VIP 小说标记
│   ├── 06_admin.sql                    # 管理员账号
│   └── 06_covers.sql                   # 封面路径
│
├── 🧩 novel-common/                    # 公共模块
│   ├── entity/                         # 实体类 ×7
│   ├── dto/                            # DTO ×8
│   ├── constant/                       # 认证常量 / 状态枚举
│   ├── exception/                      # 全局异常处理
│   ├── utils/                          # JWT 工具 / 用户上下文
│   └── config/                         # MyBatis-Plus / Redis
│
├── 🚪 novel-gateway/                   # API 网关 (8080)
│   └── AuthFilter.java                 # JWT 认证 + CORS
│
├── 👤 novel-service-user/              # 用户服务 (8081)
│   ├── UserController                  # 登录 / 注册 / 资料 / 用户列表
│   ├── UserServiceImpl                 # MD5 密码 + JWT + 书币扣减
│   └── UserMapper
│
├── 📖 novel-service-novel/             # 小说服务 (8082)
│   ├── NovelController                 # 17 个 REST 接口
│   ├── AIController                    # AI 续写接口
│   ├── NovelServiceImpl                # 付费购买 / 文件解析 / 管理
│   ├── AIServiceImpl                   # LLM API 调用 (OpenAI 兼容)
│   ├── UserFeignClient                 # Feign 调用用户服务
│   └── mapper/                         # Novel / Chapter / Category / Purchase
│
├── 📚 novel-service-reading/           # 阅读服务 (8083)
│   ├── ReadingController               # 书架 / 阅读记录 / 历史
│   ├── NovelFeignClient                # Feign 调用小说服务
│   └── mapper/                         # Bookshelf / ReadingRecord
│
└── 🎨 frontend/                        # Vue 3 前端 (3000)
    └── src/
        ├── views/                      # 页面组件 ×16
        ├── views/admin/                # 管理后台 ×5
        ├── components/                 # 通用组件 (AI 面板等)
        ├── api/                        # API 模块 ×5
        ├── stores/                     # Pinia Store ×2
        ├── router/                     # 路由 ×17
        └── assets/                     # 静态资源 + 主题
```

---

## 🎯 核心功能

### 👨‍💻 读者端

| 功能 | 描述 |
|:---|:---|
| 🏠 **首页推荐** | 最近更新小说网格展示 + 继续阅读快捷入口 |
| 📂 **分类浏览** | 玄幻 / 仙侠 / 都市 / 历史 / 科幻 / 网游 / 悬疑 / 轻小说 / 武侠 / 言情 / 军事 / 体育 |
| 🔍 **全文搜索** | 小说标题模糊搜索，即时结果 |
| 📋 **小说详情** | 封面、作者、评分、简介、统计数据、章节目录 |
| 📖 **章节阅读** | 沉浸式阅读体验，4 种阅读主题切换，自动保存进度 |
| 🤖 **AI 智能续写** | 阅读后一键触发 AI 续写，支持自定义模型和风格 |
| 💰 **付费阅读** | VIP 小说前 3 章免费试读，后续章节书币购买 |
| 📚 **书架管理** | 加入/移除书架，显示最后阅读章节 |
| 🕐 **阅读历史** | 按时间倒序展示所有阅读记录 |
| 👤 **个人中心** | 编辑资料 (昵称/邮箱/密码) + 阅读统计 |

### ✍️ 作者端

| 功能 | 描述 |
|:---|:---|
| 🎨 **创作中心** | 作品总览 (章节/字数/点击/收藏) |
| 📝 **创建小说** | 标题、分类、封面、简介 |
| 📄 **章节管理** | 新增/编辑/删除章节，自动编号和字数统计 |
| 📤 **文件导入** | 支持 `.txt` / `.docx` 解析章节内容 |
| ✏️ **富文本编辑** | contenteditable 所见即所得编辑器 |

### 🛡️ 管理端

| 功能 | 描述 |
|:---|:---|
| 🔑 **独立登录** | admin / admin，独立 localStorage 存储 |
| 📊 **数据概览** | 小说/章节/用户总数统计卡片 |
| 📖 **小说管理** | 分页 + 搜索 + 级联删除 |
| 👥 **用户管理** | 分页列表 + 详情弹窗 |
| 🚪 **安全退出** | 确认对话框退出 |

---

## 🔥 亮点特性

### 🤖 AI 智能续写

对接 OpenAI 兼容 API，支持 DeepSeek / 通义千问 / 智谱 GLM 等大模型。

- ✅ 可自定义 API 端点、模型名称、API Key
- ✅ 风格提示词模板 (原汁原味 · 幽默风趣 · 文艺唯美 · 自定义)
- ✅ 续写字数控制 (500 ~ 5000 字)
- ✅ 流式输出 & 普通输出双模式
- ✅ AES 加密存储 API Key
- ✅ 续写结果一键复制

### 🎨 阅读主题

4 种精心设计的阅读主题，CSS 变量驱动，localStorage 持久化：

| 主题 | 背景色 | 文字色 |
|:---|:---|:---|
| 🌙 夜间模式 | `#1a1a2e` | `#d0d0d0` |
| ☀️ 经典白 | `#ffffff` | `#333333` |
| 🌿 护眼绿 | `#e8f5e9` | `#2e7d32` |
| 📜 羊皮纸 | `#f5e6d3` | `#5d4037` |

### 🔒 JWT 无状态认证

- 网关层统一鉴权，白名单直通
- Bearer Token 解析后将用户信息注入下游请求头
- 用户端 & 管理端双端独立 token 体系

### 💳 付费阅读流程

```
用户点击付费章节 → 检查价格 → 检查是否已购
     ↓                           ↓
调用用户服务扣书币  ←   未购买，Feign 远程调用
     ↓
写入购买记录 → 返回完整内容
```

---

## 🗄️ 数据库设计

```
t_user ──┬── t_novel (author_id) ──── t_chapter (novel_id)
         │                                    │
         ├── t_bookshelf (user_id)            │
         ├── t_reading_record (user_id)       │
         └── t_purchase (user_id) ────────────┘ (chapter_id)

t_novel ──── t_category (category_id)
```

---

## 📡 API 一览

### 🌐 公开接口

| Method | Endpoint | 描述 |
|:---|:---|:---|
| `POST` | `/api/user/login` | 用户登录 |
| `POST` | `/api/user/register` | 用户注册 |
| `GET` | `/api/novel/home` | 首页小说列表 |
| `GET` | `/api/novel/categories` | 分类列表 |
| `GET` | `/api/novel/category/{id}` | 按分类浏览 |
| `GET` | `/api/novel/detail/{id}` | 小说详情 |
| `GET` | `/api/novel/chapters/{novelId}` | 章节列表 |
| `GET` | `/api/novel/chapter/{novelId}/{chapterId}` | 章节内容 |
| `GET` | `/api/novel/search` | 模糊搜索 |

### 🔐 需认证接口 (部分)

| Method | Endpoint | 描述 |
|:---|:---|:---|
| `GET` | `/api/user/profile` | 个人资料 |
| `PUT` | `/api/user/profile` | 更新资料 |
| `GET` | `/api/reading/bookshelf` | 书架列表 |
| `POST` | `/api/reading/bookshelf/add/{novelId}` | 加入书架 |
| `DELETE` | `/api/reading/bookshelf/remove/{novelId}` | 移出书架 |
| `GET` | `/api/reading/history` | 阅读历史 |
| `POST` | `/api/reading/record` | 保存阅读记录 |
| `GET` | `/api/novel/my` | 我的作品 |
| `POST` | `/api/novel/create` | 创建小说 |
| `POST` | `/api/novel/chapter/add` | 新增章节 |
| `PUT` | `/api/novel/chapter/update` | 修改章节 |
| `DELETE` | `/api/novel/chapter/{id}` | 删除章节 |
| `POST` | `/api/novel/chapter/purchase` | 购买章节 |
| `POST` | `/api/novel/ai/continue` | AI 续写 |
| `POST` | `/api/novel/ai/test` | 测试 AI 连接 |
| `DELETE` | `/api/novel/{id}` | 删除小说 (管理员) |
| `GET` | `/api/user/list` | 用户列表 (管理员) |
| `GET` | `/api/novel/admin/stats` | 统计数据 (管理员) |

---

## 🚀 快速开始

### 📋 前置条件

- `Java 8+` · `Maven 3.6+` · `Node.js 16+` · `Docker & Docker Compose`

### ⚡ 一键启动

```bash
./start.sh
```

脚本自动完成：

1. ✅ 环境检查 (Java / Maven / Node / Docker)
2. ✅ Docker Compose 启动 MySQL + Redis + Nacos
3. ✅ `npm install` 安装前端依赖
4. ✅ `mvn clean package -DskipTests` 构建后端
5. ✅ 依次启动 4 个微服务 (user → novel → reading → gateway)
6. ✅ 启动 Vite Dev Server
7. ✅ 健康检查

### 🔧 手动启动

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

### 🛑 停止

```bash
./stop.sh
```

### 🌍 访问地址

| 服务 | URL | 说明 |
|:---|:---|:---|
| 🏠 前端首页 | `http://localhost:3000` | 主站 |
| 🛡️ 管理后台 | `http://localhost:3000/admin/login` | admin / admin |
| 🚪 API 网关 | `http://localhost:8080` | 统一入口 |
| ⚙️ Nacos | `http://localhost:8848/nacos` | nacos / nacos |

---

## 🔑 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|:---|:---|:---|:---|
| 👑 管理员 | `admin` | `admin` | 后台管理 |
| ✍️ 作者 | `author1` | `123456` | 有已发布作品 |
| 📖 读者 | `reader1` | `123456` | 100 书币余额 |

> 💡 更多测试用户见 `sql/02_data.sql`

---

## 📸 功能预览

<table>
  <tr>
    <td><b>🏠 首页推荐</b><br/>小说网格 + 继续阅读</td>
    <td><b>📂 分类浏览</b><br/>12 个分类标签页</td>
  </tr>
  <tr>
    <td><b>📖 章节阅读</b><br/>4 种主题 + 进度保存</td>
    <td><b>🤖 AI 续写</b><br/>流式输出 + 风格选择</td>
  </tr>
  <tr>
    <td><b>🧑‍💻 个人中心</b><br/>资料编辑 + 统计</td>
    <td><b>🛡️ 管理后台</b><br/>数据概览 + 小说/用户管理</td>
  </tr>
</table>

---

## 📄 许可证

本项目仅供学习交流使用。

---

<p align="center">
  <sub>Made with ❤️ by <a href="https://github.com/EpiphanyLhx">EpiphanyLhx</a></sub>
</p>
