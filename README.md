# 学习综合平台

大二软件工程结课大作业

## 技术栈

- **后端**: Java 21 + Spring Boot 3.3.x + Spring Data JPA + Spring Security
- **数据库**: MySQL 8.0
- **前端**: Vue 3 + Vite + Element Plus
- **构建**: Maven 3.9+

## 功能模块

| 模块 | 功能 |
|------|------|
| 题库管理 | 题目的增删改查、按科目/题型/难度筛选、分页 |
| 智能组卷 | 手动勾选题目组卷 + 自动按题型/难度比例随机组卷 |
| 在线答题 | 展示试卷、客观题自动判分、错题自动收录 |
| AI学习助手 | 对话问答、题目AI解析、AI生成题目并自动入库 |
| 二手交易 | 商品发布/浏览/搜索、下单购买、模拟支付流程 |
| 用户系统 | 注册登录(JWT)、个人中心、错题本、订单管理 |

## 队友启动指南

### 1. 环境准备

确保本机安装了以下软件（版本一致）：

| 软件 | 版本 | 下载 |
|------|------|------|
| JDK | 21 | `winget install EclipseAdoptium.Temurin.21.JDK` |
| Maven | 3.9+ | `winget install Apache.Maven.3` |
| MySQL | 8.0 | `winget install Oracle.MySQL` |
| Node.js | 18+ | `winget install OpenJS.NodeJS.LTS` |

### 2. 克隆项目

```bash
git clone <仓库地址>
cd 软工大作业
```

### 3. 初始化数据库

启动 MySQL 服务后：

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS learning_platform DEFAULT CHARACTER SET utf8mb4;"
```

### 4. 配置数据库密码

修改 `learning-platform-backend/src/main/resources/application.yml` 中的密码为你自己的 MySQL 密码：

```yaml
spring:
  datasource:
    password: 你的MySQL密码
```

### 5. 启动后端

```bash
cd learning-platform-backend
mvn spring-boot:run
```

看到 `学习综合平台启动成功！` 即表示后端已就绪，端口 8080。


### 6. 启动前端（新开终端）

```bash
cd learning-platform-frontend
npm install
npm run dev
```

浏览器打开 http://localhost:5173

### 7. 测试账号

后端首次启动会自动创建测试账号：

| 用户名 | 密码 |
|--------|------|
| admin | 123456 |
| zhangsan | 123456 |

## 项目结构

```
├── learning-platform-backend/     # Spring Boot 后端
│   ├── sql/init.sql              # 数据库建表脚本
│   └── src/main/java/com/learning/
│       ├── common/               # 统一返回、异常处理
│       ├── config/               # Security、CORS、数据初始化
│       ├── controller/           # 接口层
│       ├── dto/                  # 数据传输对象
│       ├── entity/               # 数据库实体
│       ├── repository/           # 数据访问层
│       ├── service/              # 业务逻辑层
│       └── util/                 # JWT工具类
│
├── learning-platform-frontend/   # Vue 3 前端
│   └── src/
│       ├── api/                  # API 封装
│       ├── router/               # 路由配置
│       ├── views/                # 页面组件
│       └── assets/               # 全局样式
```

## 常见问题

**Q: 启动后端报 `Unsupported character encoding 'utf8mb4'`**
A: 将 `application.yml` 中的 `characterEncoding=utf8mb4` 改为 `characterEncoding=UTF-8`

**Q: MySQL 启动报 `File '.\翼-bin.index' not found`**
A: 编辑 MySQL 的 `my.ini`，注释掉 `log-bin` 那一行（行首加 `#`）

**Q: 前端页面空白**
A: 确保后端已启动，然后按 F12 打开浏览器控制台查看报错
