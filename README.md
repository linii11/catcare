# 校园流浪猫云养护平台

基于 Spring Boot 的校园流浪猫云养护平台，面向校园流浪猫的信息化管理与公益参与场景，覆盖猫咪档案、云养互动、领养申请、公告科普与后台管理等核心业务。

> 本仓库为后端服务；前端仓库请见 [catcare-web](../catcare-web)（若单独克隆，请同步获取前端项目）。

---

## 项目简介

校园流浪猫管理中常见信息分散、流程不透明、管理效率偏低等问题。本系统采用前后端分离架构，将猫咪信息、互动内容、领养流程与后台管理串联成可追踪、可维护的闭环，方便普通用户参与养护互动，也方便管理员统一审核与运维。

---

## 功能特性

### 用户端

- 用户注册 / 登录 / 退出
- 首页展示（热门猫咪、热门动态、公告入口）
- 猫咪档案浏览与详情查看
- 云养互动（发帖、评论、点赞）
- 领养中心（提交申请、查看审核状态）
- 公告与科普信息浏览
- 个人中心（资料修改、头像上传、我的动态 / 申请）

### 管理员端

- 后台数据概览与操作日志
- 猫咪档案管理（增删改、封面上传）
- 领养申请审核（通过 / 拒绝）
- 公告与科普管理
- 动态内容治理
- 用户管理与权限控制
- 数据统计查看

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.2、Spring MVC、Spring Data JPA、Spring Security、JWT |
| 前端 | Vue 3、Vite、Vue Router、Pinia、Axios |
| 数据库 | MySQL 8 |
| 构建 | Maven（后端）、npm（前端） |
| 运行环境 | JDK 17、Node.js 18+ |

---

## 项目结构

```text
catcare/                      # 后端（本仓库）
├── src/main/java/com/catcare/
│   ├── config/               # 配置、初始化、拦截器等
│   ├── controller/           # 页面路由与 API 接口
│   ├── entity/               # 实体类
│   ├── repository/           # 数据访问层
│   ├── service/              # 业务逻辑层
│   └── utils/                # 工具类
├── src/main/resources/
│   ├── application.yml       # 应用配置
│   ├── static/               # 静态资源
│   └── templates/            # 旧版模板页（兼容保留）
├── pom.xml
└── README.md

catcare-web/                  # 前端（独立仓库）
├── src/
│   ├── api/                  # 接口封装
│   ├── components/           # 公共组件
│   ├── router/               # 路由
│   ├── stores/               # Pinia 状态
│   └── views/                # 页面视图
├── package.json
└── vite.config.js
```

---

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+（前端）
- npm 9+（前端）

---

## 快速开始

### 1. 准备数据库

在 MySQL 中创建数据库：

```sql
CREATE DATABASE catcare DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

> 当前项目使用 `spring.jpa.hibernate.ddl-auto=update`，首次启动后端会根据实体自动建表/更新表结构。

### 2. 修改后端配置

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/catcare?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&zeroDateTimeBehavior=CONVERT_TO_NULL
    username: root          # 改成你的 MySQL 用户名
    password: 123456        # 改成你的 MySQL 密码
```

如需调整前后端分离地址，可同步修改：

```yaml
app:
  separated-mode: true
  frontend-url: http://127.0.0.1:5173
```

### 3. 启动后端

在 `catcare` 目录下执行：

```bash
mvn spring-boot:run
```

或使用 IDE 直接运行 Spring Boot 主启动类。

后端默认地址：`http://127.0.0.1:8080`

### 4. 启动前端

在 `catcare-web` 目录下执行：

```bash
npm install
npm run dev
```

前端默认地址：`http://127.0.0.1:5173`

开发环境下，Vite 已将 `/api`、`/images`、`/uploads` 代理到后端 `8080` 端口。

---

## 默认账号

系统启动时会自动初始化管理员账号：

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `admin` | `123456` | 管理员 |
| `ADMIN` | `123456` | 管理员 |

普通用户可通过注册页面自行创建。

---

## 核心模块说明

| 模块 | 说明 |
|------|------|
| 认证授权 | 注册登录、JWT / Session 鉴权、角色区分 |
| 猫咪档案 | 猫咪信息维护与前台展示 |
| 云养互动 | 动态发布、评论、点赞 |
| 领养中心 | 申请提交与后台审核流转 |
| 公告科普 | 平台通知与知识科普发布 |
| 个人中心 | 资料维护、头像、我的内容 |
| 后台管理 | 用户、内容、审核与数据统计 |

---

## 接口说明

前后端通过 REST API 交互，前端请求统一走 `/api/**`。

常见接口分组示例：

- `/api/auth/**`：登录注册
- `/api/cats/**`：猫咪相关
- `/api/posts/**`：动态互动
- `/api/adoptions/**`：领养申请
- `/api/notices/**`：公告科普
- `/api/profile/**`：个人中心
- `/api/admin/**`：后台管理

更完整的接口说明可参考项目内的前后端接口对照文档。

---

## 截图

> 建议补充首页、猫咪档案、云养互动、领养中心、后台管理等页面截图，提升仓库可读性。

```text
docs/screenshots/
├── home.png
├── cats.png
├── posts.png
├── adoption.png
└── admin.png
```

---

## 开发说明

- 后端遵循 Controller → Service → Repository 分层
- 前端按页面视图、接口层、状态管理分层组织
- 上传文件默认保存在项目根目录 `uploads/`，并通过 `/uploads/**` 访问
- 建议提交代码前排除 `target/`、`node_modules/`、`dist/`、本地配置与运行时上传文件

---

## 常见问题

**1. 后端启动报数据库连接失败？**  
检查 MySQL 是否启动、库名是否为 `catcare`，以及 `application.yml` 中的账号密码是否正确。

**2. 前端能打开但接口报错？**  
确认后端已启动在 `8080`，并检查 `vite.config.js` 代理配置是否正常。

**3. 登录后无法进入后台？**  
请使用管理员账号（如 `admin` / `123456`）登录；普通用户无后台权限。

**4. 图片上传后无法显示？**  
确认 `uploads` 目录存在且后端静态资源映射正常。

---

## 许可证

本项目仅用于毕业设计学习与演示，未经允许请勿用于商业用途。

---

## 作者

- 作者：周琳
- 题目：基于 Spring Boot 的校园流浪猫云养护平台的设计与实现
- 专业：计算机科学与技术
