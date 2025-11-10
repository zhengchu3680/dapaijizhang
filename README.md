# 大牌记账（dapaijizhang）

本项目实现了一个支持房间计分的系统，包含：

- **Java Spring Boot 服务端**：提供房间创建、成员加入/离开、计分和日志记录等 REST API。
- **TypeScript 前端原型**：基于 React + Vite 实现的多界面原型，涵盖首页、房间、支出等核心交互，用于对照产品附件快速迭代视觉与流程。
- **MySQL 数据存储**：记录房间、成员、计分日志和房间日志，满足 24 小时无操作自动关闭等业务需求。

## 服务端

### 运行要求

- JDK 17+
- Maven 3.9+
- MySQL 数据库，默认连接信息见 [`server/src/main/resources/application.yml`](server/src/main/resources/application.yml)。

### 启动步骤

```bash
cd server
mvn spring-boot:run
```

首次启动会自动建表。若需要修改数据库连接信息，可通过环境变量或调整 `application.yml`。

### 主要接口

| 方法 | 路径 | 描述 |
| --- | --- | --- |
| `POST` | `/api/rooms` | 创建新房间，返回包含 8 位 `roomCode` 的房间详情 |
| `GET` | `/api/rooms/{roomCode}` | 查询房间详情（成员、计分日志、操作日志等） |
| `POST` | `/api/rooms/{roomCode}/participants` | 成员加入房间，首次加入会生成日志 |
| `POST` | `/api/rooms/{roomCode}/participants/{participantId}/leave` | 成员离开房间，若房间无人则立即关闭 |
| `POST` | `/api/rooms/{roomCode}/scores` | 发起计分，支持成员之间以及台板/茶/饭等公共目标 |

房间在 24 小时内没有计分操作或所有人离开时将被关闭：

- 若产生过计分数据，将保留记录并生成关闭日志；
- 若未产生计分数据，会自动删除房间及相关成员。

## 前端原型

### 运行要求

- Node.js 18+

### 安装依赖并启动开发服务器

```bash
cd client
npm install
npm run dev
```

开发服务器默认在 `http://localhost:5173` 启动。界面包含以下几个页面：

1. **首页**：展示个人昵称、战绩统计，并提供“我要开房”“扫码进房”等操作入口。
2. **房间界面**：顶部橙色提示、成员与公共目标（茶/饭）横向滚动列表，以及计分、入房日志。
3. **支出界面**：根据设计稿提供分数与茶/饭输入框，确认支出后返回房间界面并追加日志。

当前原型以内置假数据驱动，专注于验证交互与布局；后续可将 API 调用与真实后端联动替换现有的 mock 逻辑。

## 开发辅助

- 代码风格：后端使用 Spring Boot + JPA，前端 TypeScript 启用了严格模式。
- 定时任务：服务端每小时检查一次房间状态，自动关闭超时或无人房间。
- 日志：所有关键事件（首次加入、计分、离开、自动关闭等）都会写入房间日志。
