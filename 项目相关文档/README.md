# 校园书市（CampusBookMarket）

面向校园场景的二手教材在线交易平台，覆盖教材发布、检索、收藏、订单流转、求购、交易评价与后台管理，支持学生、管理员、超级管理员三级权限分级。

## 技术栈

- **运行环境**：JDK 21、Apache Tomcat 11.0.20（Servlet 6.0 / Jakarta EE 10）
- **后端框架**：Jersey 3.1.9（JAX-RS 实现）、Jackson 2.19.2
- **连接池**：HikariCP 6.2.1
- **数据库**：H2 2.3.232 内存库（默认，免安装、启动即用）；保留 MySQL 切换能力（mysql-connector-j 9.1.0）
- **前端**：原生 HTML / CSS / JavaScript（fetch 异步请求），共 13 个静态页面
- **构建**：Maven（war 打包，自带 mvnw / mvnw.cmd 包装器）
- **测试**：JUnit Jupiter 5.13.2

## 功能模块

| 模块 | 说明 |
| --- | --- |
| 账户与权限 | 注册、登录、退出，资料与密码维护；按学生 / 管理员 / 超级管理员三级校验，未登录拦截受限资源 |
| 教材浏览 | 按关键字、学科、新旧程度、价格区间组合筛选与分页；详情展示售价、库存、新旧、浏览量与评价 |
| 教材发布 | 学生发布、编辑本人教材并上下架；我的发布列表展示库存、在售状态与发布时间 |
| 收藏 | 收藏 / 取消收藏，独立收藏列表，列表与检索结果中同步标记 |
| 交易流程 | 下单扣减库存，依次付款、交付、确认收货；取消订单回滚库存，超时未付款由定时任务自动关单 |
| 评价 | 订单完成后买卖双方相互评价，1~5 星评分，一单一评，重复评价拦截 |
| 求购 | 发布与浏览求购信息，对游客隐藏联系方式，本人或管理员可更新求购状态 |
| 后台管理 | 数据概览统计会员、教材、订单与成交情况，支持会员、教材、订单记录的检索与管理 |

## 目录结构

```
Practical Training/
├── pom.xml                          # Maven 配置（war 打包）
├── mvnw / mvnw.cmd                  # Maven Wrapper
├── .gitignore
├── db/                              # 建表脚本（schema.sql 副本）
├── data/                             # 运行时数据目录（预留）
├── uploads/                         # 上传教材封面存放目录
├── 项目相关文档/
│   ├── README.md                     # 本说明
│   ├── AI_LOG.md                     # AI 使用日志
│   ├── 需求规格说明书.docx
│   ├── 架构设计说明书.docx
│   ├── 数据库设计说明书.docx
│   ├── 接口清单.docx
│   ├── 测试用例与报告.docx
│   ├── 部署说明.docx
│   ├── 工程总结报告.docx
│   ├── 答辩PPT.pptx
│   └── 页面截图/                     # 各页面运行截图
└── src/
    ├── main/
    │   ├── java/com/campus/market/
    │   │   ├── config/               # 启动监听、JAX-RS 应用、过滤器、异常映射
    │   │   ├── resource/             # JAX-RS 接口资源
    │   │   ├── service/              # 业务服务
    │   │   ├── dao/                  # 数据访问
    │   │   ├── model/ dto/ vo/       # 实体 / 表单 / 视图
    │   │   ├── common/               # 统一返回、分页、异常、口令工具
    │   │   ├── scheduler/            # 超时关单定时任务
    │   │   └── util/                  # 通用工具
    │   ├── resources/
    │   │   ├── db.properties         # 数据库连接配置
    │   │   └── db/schema.sql         # 建表脚本（幂等）
    │   └── webapp/                   # 前端页面、css、js
    └── test/java/                     # 单元测试
```

## 快速启动

### 方式一：IntelliJ IDEA 部署

1. 用 IDEA 打开项目根目录（含 `pom.xml`），等待 Maven 导入完成。
2. 项目 SDK 设置为 JDK 21。
3. 运行配置添加 Tomcat Server（Local），选择 Tomcat 11.0.20。
4. Deployment 添加 `CampusBookMarket:war exploded`，Application context 设为 `/CampusBookMarket`。
5. 启动后访问 <http://localhost:8080/CampusBookMarket/>，默认首页为 `home.html`。

### 方式二：WAR 包部署

```bash
# 在项目根目录打包
mvnw.cmd clean package -DskipTests
```

将 `target/CampusBookMarket.war` 复制到 Tomcat 的 `webapps` 目录，启动 Tomcat 即可；访问路径为 `/CampusBookMarket/`。

后端接口统一挂载在 `/api/*` 下，由 Jersey Servlet 处理。

## 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 超级管理员 | admin | root123 |
| 管理员 | teacher | 123456 |
| 学生 | student | 123456 |

## 数据库切换（H2 → MySQL）

1. 本机创建数据库 `campus_market`（字符集 utf8mb4）。
2. 编辑 `src/main/resources/db.properties`，注释 H2 配置，放开 MySQL 驱动、URL、用户名与密码。
3. 重新打包部署；首次启动自动执行 `schema.sql` 建表并写入演示数据。

## 数据库表（8 张）

| 表名 | 说明 |
| --- | --- |
| `member` | 会员表（学生 / 管理员共用，按角色区分） |
| `subject` | 学科分类表 |
| `textbook` | 教材表（库存、新旧、售价、在售状态等） |
| `trade_order` | 交易订单表 |
| `order_line` | 订单明细表（下单书名与价格快照） |
| `book_review` | 教材评价表（一单一评） |
| `bookmark` | 收藏表 |
| `purchase_wish` | 求购信息表 |

## 测试

```bash
mvnw.cmd test
```

当前包含口令工具与交易主流程共 **10** 个单元测试用例（口令工具 3 个、交易流程 7 个），全部通过。

## 健康检查

- 接口：`GET /api/health`
- 返回应用名、当前时间与数据库状态（`database: 正常`）。
