# Blog New —— 全栈博客系统

> 基于 **Spring Boot 3 + Vue 3** 的前后端分离博客应用，支持用户注册登录、Markdown 文章发布、MinIO 图片存储、Redis 浏览量统计与热门榜。

---

## 目录

- [1. 项目概述](#1-项目概述)
- [2. 技术栈](#2-技术栈)
  - [2.1 后端](#21-后端)
  - [2.2 前端](#22-前端)
  - [2.3 基础设施](#23-基础设施)
- [3. 目录结构](#3-目录结构)
- [4. 数据库设计](#4-数据库设计)
  - [4.1 blog_user 用户表](#41-blog_user-用户表)
  - [4.2 blog_post 文章表](#42-blog_post-文章表)
- [5. Redis Key 设计](#5-redis-key-设计)
- [6. 核心模块说明](#6-核心模块说明)
  - [6.1 用户鉴权（JWT + Spring Security）](#61-用户鉴权jwt--spring-security)
  - [6.2 文件存储（MinIO）](#62-文件存储minio)
  - [6.3 浏览量统计](#63-浏览量统计)
  - [6.4 文章图片代理](#64-文章图片代理)
- [7. API 接口清单](#7-api-接口清单)
  - [7.1 用户模块 `/user`](#71-用户模块-user)
  - [7.2 文章模块 `/post`](#72-文章模块-post)
- [8. 安全配置要点](#8-安全配置要点)
- [9. 快速启动](#9-快速启动)
  - [9.1 前置条件](#91-前置条件)
  - [9.2 后端启动](#92-后端启动)
  - [9.3 前端启动](#93-前端启动)

---

## 1. 项目概述

Blog New 是一个学习/个人使用的博客平台，主要功能包括：

| 功能 | 说明 |
| --- | --- |
| 用户系统 | 注册、登录、JWT 鉴权、头像上传 |
| 文章管理 | Markdown 富文本编辑、草稿/发布状态、标签与分类 |
| 图片存储 | MinIO 对象存储 + 后端代理访问（URL 永不过期） |
| 浏览量 | Redis 实时计数、IP 去重、定时回刷 DB、热门文章榜 |
| 前端界面 | Vue 3 + Element Plus，响应式布局，支持移动端 |

项目**前后端分离**：后端端口 `8080`，前端开发端口由 Vite 管理，前端通过代理转发 `/api` 请求到后端。

---

## 2. 技术栈

### 2.1 后端

| 组件 | 版本 | 用途 |
| --- | --- | --- |
| Java | 17 | 运行环境 |
| Spring Boot | 3.0.2 | 应用框架 |
| Spring Security | 6.x | 安全框架（requestMatchers 替代 antMatchers） |
| MyBatis-Plus | 3.5.5 | ORM 持久层，简化 CRUD |
| JJWT | 0.12.3 | JWT 令牌生成与校验 |
| MinIO SDK | 8.5.17 | 对象存储客户端 |
| Lombok | — | 代码简化（Setter/Getter 等） |

### 2.2 前端

| 组件 | 版本 | 用途 |
| --- | --- | --- |
| Vue | 3.5.x | 渐进式前端框架 |
| Vue Router | 5.2.x | 前端路由 |
| Pinia | 4.x | 状态管理（登录态、用户信息） |
| Element Plus | 2.14.x | UI 组件库 |
| md-editor-v3 | 6.x | Markdown 编辑器 |
| Vite | 8.x | 构建工具与开发服务器 |
| TypeScript | 6.x | 类型安全 |

### 2.3 基础设施

| 组件 | 默认地址 | 说明 |
| --- | --- | --- |
| MySQL | `localhost:3306/blog_test` | 关系型数据库 |
| Redis | `localhost:6379` | 缓存、浏览量计数、热门榜 |
| MinIO | `http://localhost:9000` | 对象存储，bucket `blog` |

---

## 3. 目录结构

```
blog_new/
├── src/main/java/com/example/blog_new/
│   ├── BlogNewApplication.java          # Spring Boot 启动类（开启定时任务）
│   ├── config/
│   │   ├── minio/MinioConfig.java        # MinIO 客户端初始化
│   │   ├── mybatisplus/AutoFillMetaObjectHandler.java  # create_time/update_time 自动填充
│   │   ├── redis/RedisConfig.java       # Redis 序列化配置（Jackson JSON）
│   │   └── securty/                     # 安全相关配置
│   │       ├── SecurityConfig.java       # Spring Security 主配置（放行/拦截规则）
│   │       ├── JwtAuthenticationFilter.java  # JWT 过滤器（请求头令牌解析）
│   │       └── JwtUtils.java             # JWT 生成/校验工具
│   ├── controller/
│   │   ├── UserController.java          # /register /login /user/avatar /user/info
│   │   └── PostController.java          # /post /post/list /post/hot /post/image/** 等
│   ├── entity/
│   │   ├── User.java                    # 对应 blog_user 表
│   │   ├── Post.java                    # 对应 blog_post 表
│   │   └── dto/                         # 数据传输对象（PostRequest / PostDetailDto 等）
│   ├── exception/
│   │   └── GlobalExceptionHandlerAdvice.java  # 全局异常统一处理
│   ├── mapper/                          # MyBatis-Plus Mapper 接口
│   ├── service/
│   │   ├── IUserService.java / IPostService.java / IMinioService.java
│   │   └── impl/                        # 实现类：UserServiceImpl, PostServiceImpl, MinioService, ViewCountService
│   └── vo/
│       └── ResponseMessage.java          # 统一响应封装 {statusCode, message, data}
├── src/main/resources/
│   ├── application.yml                  # 应用配置（DB / Redis / MinIO / JWT）
│   └── mapper/*.xml                     # 自定义 SQL
├── frontend/                            # Vue 3 前端项目
│   ├── src/
│   │   ├── App.vue
│   │   ├── main.ts
│   │   ├── views/                       # HomeView / PostDetail / PostEditor / LoginAndRegister / ProfileView
│   │   ├── stores/                      # Pinia store（用户登录态）
│   │   ├── api/                         # Axios 封装的后端请求
│   │   └── components/                  # 公共组件
│   ├── vite.config.ts
│   └── package.json
└── pom.xml                              # Maven 依赖管理
```

---

## 4. 数据库设计

> 当前项目未附带 SQL 脚本，需手动执行下列 DDL 创建表结构。

### 4.1 blog_user 用户表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | INT PRIMARY KEY AUTO_INCREMENT | 主键 |
| username | VARCHAR | 用户名（唯一，注册时 BCrypt 加密存储密码） |
| password | VARCHAR | BCrypt 哈希值（不返回给前端） |
| email | VARCHAR | 邮箱（可选） |
| avatar | VARCHAR | MinIO objectKey（如 `avatar/xxx.png`），短路径，永不过期 |

### 4.2 blog_post 文章表

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | BIGINT PRIMARY KEY AUTO_INCREMENT | 主键 |
| author_id | INT | 作者用户 id |
| title | VARCHAR | 文章标题 |
| content | TEXT | Markdown 原文 |
| excerpt | VARCHAR | 摘要 |
| cover | VARCHAR | 封面 objectKey |
| category | VARCHAR | 分类 |
| tags | VARCHAR | 标签，**逗号分隔**字符串（写入时 List → String，读取时 String → List） |
| status | TINYINT | `0` 草稿 / `1` 已发布 |
| view_count | BIGINT | 浏览量权威总量（DB 基线） |
| create_time | DATETIME | 自动填充 |
| update_time | DATETIME | 自动填充 |

**联查字段**（非表字段）：`author_name` — 通过 JOIN `blog_user` 表获取。

---

## 5. Redis Key 设计

统一使用 `blog:` 前缀，避免 key 冲突：

| Key 模式 | 类型 | 用途 |
| --- | --- | --- |
| `blog:view:ip:{postId}:{ipHash}` | String（TTL 24h） | IP 去重标记，防止同一访客重复计数 |
| `blog:view:incr:{postId}` | String（整数） | 当前运行期尚未落库的浏览增量 |
| `blog:view:hot` | ZSET（score = 浏览量） | 热门文章榜，按浏览量排序取前 N |

> **冷启动预热**：应用启动时 `@PostConstruct` 自动从 MySQL 把所有已发布文章的 `view_count` 载入热门榜 ZSET，防止 Redis 重启后榜单为空。

---

## 6. 核心模块说明

### 6.1 用户鉴权（JWT + Spring Security）

**流程**：

```
登录 → BCrypt 校验密码 → 生成 JWT（有效期 7 天）→ 返回给前端
请求 → Authorization: Bearer <token> → JwtAuthenticationFilter 校验 → 写入 SecurityContext
```

- JWT 密钥和有效期在 `application.yml` 的 `jwt.secret` / `jwt.expiration` 中配置
- 密码使用 **BCryptPasswordEncoder** 加密存储（登录时比对哈希值）
- 无状态会话：`sessionCreationPolicy(STATELESS)`，不使用服务端 Session

**放行接口**（见 `SecurityConfig.java`）：
- `/register`、`/login` — 公开注册登录
- `/post/list`、`/post/hot`、`GET /post/{id}` — 公开浏览文章
- `/post/image/**` — Markdown 内嵌图片，`<img>` 请求不带 Authorization header

### 6.2 文件存储（MinIO）

| 场景 | objectKey 生成 | 存储方式 |
| --- | --- | --- |
| 用户头像 | `avatar/{uuid}.{ext}` | DB 存 objectKey → 返回时**动态**转换为 MinIO 预签名 URL |
| 文章内嵌图 | 随机生成 | 返回**后端代理 URL** `/api/post/image/{objectKey}` → Markdown 里永久有效 |
| 文章封面 | 随机生成 | 同文章内嵌图 |

**关键设计**：
- DB **永远只存 objectKey**（短路径），不存预签名 URL（预签名 URL 有时效性，过期后图片会 404）
- 头像展示时在 Controller 层实时调用 `getPresignedUrl()` 生成有过期时间的临时访问地址
- 文章内嵌图通过后端 `/post/image/{*objectKey}` **流式代理** MinIO 对象，Markdown 中直接写代理地址，永不过期

### 6.3 浏览量统计

**三层架构**：

```
MySQL (view_count)  ← 定时回刷 ←  Redis (INCR 计数 + ZSET 热门榜)  ←  实时浏览请求
         ↑ 基线                     ↑ 热缓冲                              ↑ 24h IP 去重
```

1. **浏览请求**：访问 `/post/{id}` 时触发 `ViewCountService.recordView()`
2. **IP 去重**：`SETNX blog:view:ip:{postId}:{ipHash} "1" EX 86400`
3. **增量计数**：`INCR blog:view:incr:{postId}`
4. **热门榜**：`ZINCRBY blog:view:hot 1 {postId}`
5. **定时回刷**：每 60 秒扫描所有 `incr` key，通过 **GETSET** 原子取出并清零增量，写入 MySQL `blog_post.view_count`

**读取总量** = `DB 基线 + Redis 当前增量`

### 6.4 文章图片代理

```
浏览器请求 /api/post/image/avatar/xxx.png
        ↓
PostController.getImage()
        ↓
路径变量归一化 (去除前导 /) + 防越权校验 (禁止 ..)
        ↓
MinIO getObject(objectKey) → InputStream
        ↓
StreamUtils.copy → HttpServletResponse + Cache-Control: max-age=604800 (浏览器缓存 7 天)
```

**Spring Boot 3 路径匹配注意**：使用 `{*objectKey}`（PathPattern 剩余路径变量）才能正确捕获含子目录的 objectKey（如 `avatar/xxx.png`）。`{objectKey:.+}` 在 Spring Boot 3 的 PathPatternParser 下**不再支持**嵌套路径。

---

## 7. API 接口清单

所有响应统一格式：

```json
{
  "statusCode": 200,
  "message": "success",
  "data": ...
}
```

| 状态码 | 含义 |
| --- | --- |
| 200 | 成功 |
| 501 | 业务错误（文件为空、无权限等） |
| 401 | 未登录（JWT 缺失/过期） |
| 403 | 禁止访问（越权、IP 禁止） |
| 404 | 资源不存在 |

### 7.1 用户模块 `/user`

| 方法 | 路径 | 认证 | 说明 | 请求体 | 返回 |
| --- | --- | --- | --- | --- | --- |
| POST | `/register` | ❌ | 用户注册 | `{username, password}` | `200` 成功 / `501` 用户名重复 |
| POST | `/login` | ❌ | 用户登录 | `{username, password}` | `data = JWT 令牌字符串` |
| POST | `/user/avatar` | ✅ | 上传头像 | `MultipartFile file` (form-data) | `data = 预签名 URL` |
| GET | `/user/info` | ✅ | 获取当前用户信息 | — | `data = UserDto`（含头像预签名 URL） |

### 7.2 文章模块 `/post`

| 方法 | 路径 | 认证 | 说明 | 请求体 | 返回 |
| --- | --- | --- | --- | --- | --- |
| POST | `/post` | ✅ | 创建文章 | `PostRequest` (JSON) | `data = 新文章 ID` |
| PUT | `/post/{id}` | ✅ | 更新文章 | `PostRequest` (JSON) | `void` |
| GET | `/post/{id}/edit` | ✅ | 获取文章用于编辑 | — | `PostEditDto`（含 Markdown 原文） |
| GET | `/post/{id}` | ❌ | 文章详情（浏览） | — | `PostDetailDto` |
| POST | `/post/upload-img` | ✅ | Markdown 编辑器图片上传 | `MultipartFile file` | `data = 代理 URL` |
| GET | `/post/image/{*objectKey}` | ❌ | 图片流式代理 | — | 图片二进制流 |
| GET | `/post/list` | ❌ | 文章列表（按创建时间倒序） | — | `List<PostListItemDto>` |
| GET | `/post/hot` | ❌ | 热门文章榜 | Query: `limit` (默认 5) | `List<PostListItemDto>` |

**PostRequest 结构**（创建/更新文章）：

```json
{
  "title": "文章标题",
  "content": "# Markdown 原文",
  "excerpt": "摘要",
  "cover": "/api/post/image/xxx.png",
  "category": "后端",
  "tags": ["Spring", "Java"],
  "status": 1
}
```

> 前端传 `tags: List<String>`，Controller → Service 内部用 `String.join(",", tags)` 存入 DB。

---

## 8. 安全配置要点

`SecurityConfig.java` 使用 Spring Security 6 的 **Lambda DSL**：

```java
.requestMatchers("/register", "/login").permitAll()
.requestMatchers("/post/image/**").permitAll()
.requestMatchers("/post/list").permitAll()
.requestMatchers("/post/hot").permitAll()
.requestMatchers(HttpMethod.GET, "/post/{id}").permitAll()
.anyRequest().authenticated()
```

- **CSRF 已禁用**（无状态 API，使用 JWT token 代替 Cookie）
- **密码加密**：BCryptPasswordEncoder
- **过滤器链**：JwtAuthenticationFilter → UsernamePasswordAuthenticationFilter（前者先执行，成功后把登录信息写入 SecurityContext）

---

## 9. 快速启动

### 9.1 前置条件

| 软件 | 版本要求 |
| --- | --- |
| JDK | 17+ |
| Maven | 3.8+ |
| Node.js | 22.18+ 或 24.12+ |
| MySQL | 5.7+ / 8.x |
| Redis | 6.x+ |
| MinIO | 最新稳定版 |

**MinIO 初始化**：创建 bucket `blog`，访问密钥默认 `minioadmin/minioadmin`。

### 9.2 后端启动

```bash
# 1. 修改 application.yml 中的 DB / Redis / MinIO 连接信息
# 2. 在 MySQL 中手动执行建表 DDL（见第 4 节）
# 3. Maven 构建并运行
mvn clean package -DskipTests
mvn spring-boot:run
```

服务启动后监听 `http://localhost:8080`。

### 9.3 前端启动

```bash
cd frontend
npm install
npm run dev
```

Vite 开发服务器启动后自动代理 `/api` → `http://localhost:8080/api`。

**构建生产包**：

```bash
npm run build
# 产物在 frontend/dist/，可直接部署到 Nginx 或后端静态目录
```
