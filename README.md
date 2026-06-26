<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://img.shields.io/badge/%E5%B0%8F%E8%AF%B4%E9%98%85%E8%AF%BB%E5%B9%B3%E5%8F%B0-1a1a2e?style=for-the-badge&logo=read-the-docs&logoColor=white">
    <img alt="Novel Reading Platform" src="https://img.shields.io/badge/%E5%B0%8F%E8%AF%B4%E9%98%85%E8%AF%BB%E5%B9%B3%E5%8F%B0-8B0000?style=for-the-badge&logo=read-the-docs&logoColor=white">
  </picture>
</p>

<p align="center">
  基于 <b>Spring Cloud</b> 微服务架构 + <b>Vue 3</b> 的全栈小说阅读平台，模拟起点中文网核心功能。
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-8+-orange?logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen?logo=springboot&logoColor=white" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Spring%20Cloud-2021.0.9-6DB33F?logo=spring&logoColor=white" alt="Spring Cloud">
  <img src="https://img.shields.io/badge/Vue-3.4+-4FC08D?logo=vuedotjs&logoColor=white" alt="Vue 3">
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white" alt="MySQL">
  <img src="https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white" alt="Redis">
  <img src="https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white" alt="Docker">
  <img src="https://img.shields.io/badge/License-MIT-yellow" alt="License">
</p>

---

## 项目简介

一个功能丰富的网络小说阅读平台，涵盖以下核心模块：

- 小说浏览、搜索与分类发现
- 章节阅读，支持多种视觉主题
- 个人书架与阅读历史追踪
- 虚拟书币付费章节系统
- 作者后台，支持小说与章节管理
- **AI 智能续写**功能
- 完整管理后台，支持用户与内容管理

> 适合作为 Spring Cloud 微服务与 Vue 3 的实战参考项目。

---

## 系统架构

```
                    浏览器 (Vite Dev Server :3000)
                  Vue 3 / Element Plus / Pinia
                            |
                         /api (代理)
                            |
                   Spring Cloud Gateway (:8080)
                 JWT 鉴权 / 路由转发 / CORS
                    /        |         \
          用户服务        小说服务        阅读服务
          (:8081)        (:8082)        (:8083)
         登录注册        小说 CRUD         书架
         书币管理        章节管理        阅读记录
         用户管理        搜索/购买        阅读历史
                         AI 续写
                    \        |         /
               MySQL 8.0  ·  Redis 7  ·  Nacos 2.2
```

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
| 微服务 | Spring Cloud / Alibaba | 2021.0.9 / 2021.0.5.0 |
| 网关 | Spring Cloud Gateway | reactive |
| 注册中心 | Nacos | 2.2.3 |
| ORM | MyBatis-Plus | 3.5.7 |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis | 7 |
| 认证 | JWT (jjwt 0.12.6) | 无状态 |
| 容器化 | Docker & Docker Compose | - |

---

## 项目结构

```
novel-platform/
├── novel-common/               # 公共模块
│   ├── dto/                   数据传输对象 (Result, PageResult 等)
│   ├── entity/                JPA 实体 (User, Novel, Chapter 等)
│   ├── constant/              认证常量、小说状态枚举
│   ├── utils/                 JWT 工具类、UserContext
│   ├── config/                MyBatis-Plus、Redis、WebMvc 配置
│   └── exception/             业务异常、全局异常处理器
│
├── novel-gateway/              API 网关 (:8080)
│   └── filter/
│       └── AuthFilter         全局 JWT 认证过滤器
│
├── novel-service-user/         用户服务 (:8081)
│   ├── controller/            登录、注册、个人资料、书币
│   ├── service/               业务逻辑
│   └── mapper/                MyBatis-Plus 映射器
│
├── novel-service-novel/        小说服务 (:8082)
│   ├── controller/            小说 CRUD、章节、购买、AI
│   ├── service/               业务逻辑 + AI 续写
│   ├── feign/                 Feign 客户端 (用户服务)
│   └── mapper/                MyBatis-Plus 映射器
│
├── novel-service-reading/      阅读服务 (:8083)
│   ├── controller/            书架、阅读记录、历史
│   ├── service/               业务逻辑
│   ├── feign/                 Feign 客户端 (小说服务)
│   └── mapper/                MyBatis-Plus 映射器
│
├── frontend/                   Vue 3 前端应用
│   ├── src/
│   │   ├── views/             12 个页面组件
│   │   ├── api/               Axios API 模块
│   │   ├── router/            Vue Router，含路由守卫
│   │   ├── store/             Pinia 状态管理
│   │   ├── components/        共享组件
│   │   └── utils/             工具函数
│   └── index.html
│
├── sql/                        数据库脚本
│   ├── 01_schema.sql          建表
│   ├── 02_data.sql            初始数据
│   ├── 03_chapters.sql        章节内容
│   ├── 04_pay.sql             支付记录
│   ├── 05_vip.sql             VIP 数据
│   └── 06_admin.sql           管理员账号
│
├── docker-compose.yml          MySQL + Redis + Nacos
├── start.sh                    一键启动脚本
└── stop.sh                     停止脚本
```

---

## 核心功能

### 阅读体验
- **4 种阅读主题** — 夜间模式、经典白、护眼绿、羊皮纸
- 上下章导航，阅读进度跨设备自动保存
- 字号自由调节

### 用户系统
- JWT 无状态认证，用户端与管理端独立 Token
- 虚拟书币系统，支持付费章节购买
- 购买记录与已购内容管理

### 书架与历史
- 小说加入/移出书架
- 完整阅读历史，记录上次阅读位置
- 一键继续阅读

### 付费阅读流程
```
用户点击付费章节 → 检查价格 → 是否已购买？
                                    ↓
        调用用户服务扣书币  ←  否  →  记录购买
                                    ↓
                          返回完整章节内容
```

### AI 智能续写
- 兼容 OpenAI 格式的 API（OpenAI、DeepSeek、通义千问、智谱 GLM、Moonshot、硅基流动）
- 可配置模型、温度、最大 Token 数
- 流式输出架构，支持连接测试

### 管理后台
- 平台数据概览统计
- 小说与用户管理（增删改查）
- 独立 JWT 鉴权，管理员路由守卫

---

## 数据库设计

```
t_user ──┬── t_novel (author_id) ──── t_chapter (novel_id)
         │                                    │
         ├── t_bookshelf (user_id)            │
         ├── t_reading_record (user_id)       │
         └── t_purchase (user_id) ────────────┘ (chapter_id)

t_novel ──── t_category (category_id)
```

---

## 接口一览

### 公开接口（无需登录）

| 方法 | 路径 | 说明 |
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

### 需认证接口（部分）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/user/profile` | 个人资料 |
| POST | `/api/reading/bookshelf/add/{novelId}` | 加入书架 |
| DELETE | `/api/reading/bookshelf/remove/{novelId}` | 移出书架 |
| POST | `/api/reading/record` | 保存阅读记录 |
| GET | `/api/reading/history` | 阅读历史 |
| POST | `/api/novel/create` | 创建小说 |
| POST | `/api/novel/chapter/add` | 新增章节 |
| POST | `/api/novel/chapter/purchase` | 购买章节 |
| POST | `/api/novel/ai/continue` | AI 续写 |
| DELETE | `/api/novel/{id}` | 删除小说（管理员） |
| GET | `/api/user/list` | 用户列表（管理员） |
| GET | `/api/novel/admin/stats` | 平台统计（管理员） |

---

## 快速开始

### 前置条件

- Java 8+
- Maven 3.6+
- Node.js 16+
- Docker & Docker Compose

### 一键启动

```bash
./start.sh
```

脚本自动完成：

1. 环境检查（Java、Maven、Node、Docker）
2. Docker Compose 启动 MySQL + Redis + Nacos
3. 前端依赖安装（`npm install`）
4. 后端构建（`mvn clean package -DskipTests`）
5. 依次启动微服务（user → novel → reading → gateway）
6. 启动 Vite Dev Server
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

### 停止

```bash
./stop.sh
```

### 访问地址

| 服务 | URL | 登录信息 |
|------|-----|----------|
| 前端首页 | `http://localhost:3000` | - |
| 管理后台 | `http://localhost:3000/admin/login` | admin / admin |
| API 网关 | `http://localhost:8080` | - |
| Nacos 控制台 | `http://localhost:8848/nacos` | nacos / nacos |

---

## 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | `admin` | `admin` | 完整管理权限 |
| 作者 | `author1` | `123456` | 有已发布作品 |
| 读者 | `reader1` | `123456` | 100 书币余额 |

> 更多测试用户见 `sql/02_data.sql`。

---

## 功能页面

| 页面 | 说明 |
|------|------|
| **首页** — Hero 区域、继续阅读、最近更新小说网格 |
| **分类浏览** — 12 个分类标签页浏览 |
| **章节阅读** — 4 种主题、字号调节、进度自动保存 |
| **AI 续写** — 流式输出、风格选择 |
| **个人中心** — 资料编辑、统计信息 |
| **管理后台** — 数据概览、小说管理、用户管理 |

---

## 许可证

本项目仅供学习交流使用。

---

<p align="center">
  <sub>Built by <a href="https://github.com/EpiphanyLhx">EpiphanyLhx</a></sub>
</p>
