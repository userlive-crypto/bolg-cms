# Blog CMS

前后端分离的博客内容管理系统。技术栈：Spring Boot 3 + MyBatis + 自定义 JWT + Vue3 + Element Plus + MySQL。

> 说明：本项目为实训测试项目，登录密码为**明文存储**（未启用 BCrypt 加密）。

## 目录结构

```
blog-cms/
├── blog-server/   后端（Spring Boot）
├── blog-web/      前端（Vue3 + Vite）
└── sql/           数据库脚本
```

## 环境要求

- JDK 17+
- Maven 3.9+
- Node.js 18+
- MySQL 8.0

## 启动步骤

### 1. 初始化数据库

```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/seed.sql
```

### 2. 启动后端

修改 `blog-server/src/main/resources/application-dev.yml` 中的数据库账号密码，然后：

```bash
cd blog-server
mvn spring-boot:run
```

后端地址：http://localhost:8080/api

### 3. 启动前端

```bash
cd blog-web
npm install
npm run dev
```

前端地址：http://localhost:5173

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| user | user123 | 普通用户 |

## 主要页面

- 后台管理：`/`（仪表盘、文章、分类、标签、评论、用户管理）
- 前台首页：`/home`
- 文章详情：`/post/:id`
