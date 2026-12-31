# 基于SpringBoot的在线练习与学习诊断系统

> Design and Implementation of Online Practice and Learning Diagnosis System Based on Spring Boot

面向所有访问者的开放式在线练习与学情诊断平台：访问者自助注册登录后，可按学科/知识点进行在线练习，系统自动判分并记录答题明细；交卷后基于知识点掌握度模型生成**学情诊断报告**（总体掌握度、知识点雷达图、薄弱知识点、学习建议），并支持错题本、学习趋势与薄弱知识点专项练习推荐。管理员在后台维护学科、知识点、题库与公告，并查看平台统计与题目质量分析。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Spring Boot 2.7.18、MyBatis-Plus 3.5.3.1、Spring Validation、JWT（jjwt 0.11.5）、spring-security-crypto（BCrypt）、springdoc-openapi（Swagger UI） |
| 数据库 | MySQL 8.0（库名 `practice_diagnosis`） |
| 前端 | Vue 3 + Vite 5 + Vue Router 4 + Pinia 2 + Element Plus 2 + Axios + ECharts 5 |
| 构建 | Maven 3.9+ / JDK 8；npm（Node 18+） |

## 目录结构

```
exercise
├── pom.xml                          # 后端 Maven 配置
├── src/main/java/com/ediso/practice
│   ├── PracticeDiagnosisApplication.java
│   ├── common/                      # Result、PageResult、异常处理、UserContext
│   ├── config/                      # MyBatis-Plus、Jackson、CORS/拦截器、Swagger、DataInitializer
│   ├── interceptor/                 # JwtInterceptor、AdminInterceptor
│   ├── util/JwtUtil.java
│   ├── entity/  mapper/  dto/  vo/
│   ├── service/                     # Auth/User/Subject/KnowledgePoint/Question/Practice/WrongQuestion/Diagnosis/Notice/Stats
│   └── controller/                  # 用户端接口 + admin/ 管理端接口
├── src/main/resources
│   ├── application.yml
│   └── db/schema.sql, db/data.sql   # 建表脚本 + 种子数据（3 学科、26 知识点、32 道示例题、公告）
├── frontend/                        # Vue 3 前端
│   └── src/{api,stores,router,layouts,views,utils,styles}
├── docs/需求分析.md
└── README.md
```

## 功能清单

**用户端（所有访问者，自助注册）**
- 注册 / 登录 / 个人信息 / 修改密码
- 首页：公告、学科卡片、快捷入口、最近练习、学习趋势
- 在线练习：选学科、知识点（可多选）、题量、难度，随机抽题；答题页支持答题卡、倒计时、暂存答案、断点恢复、超时自动交卷
- 自动判分：单选/判断精确匹配，多选全对满分、漏选半分、错选 0 分，填空忽略大小写（支持 `|` 分隔多个可接受答案）
- 练习记录与结果回顾（含答案解析）
- 错题本：自动收录、标记掌握、移除、错题重练
- 学情诊断：总体掌握度、知识点雷达图、薄弱知识点、学习建议、历史报告、学习趋势折线图、薄弱知识点一键推荐专项练习

**管理端（ADMIN）**
- 控制台：用户数、题目数、练习次数、近 7 天活跃用户与趋势图、学科练习分布
- 用户管理、学科管理、知识点管理（树形）、题库管理（单选/多选/判断/填空，多知识点关联）、公告管理、操作日志、题目正确率分析

## 快速开始

### 1. 初始化数据库

```bash
mysql -uroot -p --default-character-set=utf8mb4 < src/main/resources/db/schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < src/main/resources/db/data.sql
```

> 也可在 Navicat / DataGrip 中依次执行 `src/main/resources/db/schema.sql`、`data.sql`。

### 2. 启动后端

修改 `src/main/resources/application.yml` 中的数据库账号密码（默认 `root / 123456`，端口 `8081`；若 8080 空闲可改回 8080）。

```bash
mvn spring-boot:run
# 或
mvn -DskipTests package
java -jar target/practice-diagnosis-system-1.0.0.jar
```

- 接口文档（Swagger UI）：http://localhost:8081/swagger-ui.html
- 首次启动会自动创建默认账号（`DataInitializer`）：
  - 管理员：`admin / admin123`
  - 演示用户：`demo / 123456`

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

访问 http://localhost:5173 （Vite 已配置 `/api` 代理到 `http://localhost:8081`）。

生产构建：`npm run build`，产物在 `frontend/dist`，可交由 Nginx 托管并反向代理 `/api`。

## 学情诊断模型（规则版）

- 难度权重：易 `1.0`、中 `1.2`、难 `1.5`
- 时间衰减：`decay = 0.5 ^ (距今天数 / 半衰期)`，半衰期默认 30 天
- 知识点掌握度：`mastery = Σ(是否正确 × 难度权重 × decay) / Σ(难度权重 × decay) × 100`
- 状态判定：
  - `INSUFFICIENT`：该知识点答题数 < 3（样本不足，暂不诊断）
  - `WEAK`：掌握度 < 60，或近 3 次相关答题正确率 < 50%
  - `GOOD`：其余
- 总体掌握度：各知识点掌握度按答题数加权平均
- 相关参数均可在 `application.yml` 的 `app.diagnosis` 下调整（便于论文做参数对比实验）

## 主要接口（前缀 `/api`）

| 模块 | 接口 |
| --- | --- |
| 认证 | `POST /auth/register`、`POST /auth/login`、`GET /auth/me` |
| 用户 | `GET/PUT /user/profile`、`PUT /user/password` |
| 基础数据 | `GET /subjects`、`GET /knowledge-points/tree?subjectId=`、`GET /notices` |
| 练习 | `POST /practice/start`、`GET /practice/records`、`GET /practice/{id}`、`PUT /practice/{id}/answer`、`POST /practice/{id}/submit`、`GET /practice/{id}/result` |
| 错题本 | `GET /wrong-questions`、`PUT /wrong-questions/{id}/master`、`DELETE /wrong-questions/{id}`、`POST /wrong-questions/practice` |
| 诊断 | `GET /diagnosis/overview`、`POST /diagnosis/generate`、`GET /diagnosis/trend`、`GET /diagnosis/reports`、`POST /diagnosis/recommend-practice` |
| 管理端 | `/admin/users`、`/admin/subjects`、`/admin/knowledge-points`、`/admin/questions`、`/admin/notices`、`/admin/stats/*`、`/admin/logs` |

完整接口与页面说明见 `docs/需求分析.md` 及 Swagger UI。

## 安全与设计说明

- 密码 BCrypt 加密存储；JWT 鉴权（默认 72 小时过期），`/api/admin/**` 需 ADMIN 角色
- 用户只能访问自己的练习记录、错题本与诊断报告（服务层校验归属）
- 交卷使用 `DOING → SUBMITTED` 条件更新保证幂等，重复提交返回同一结果
- 非 GET 请求自动记录操作日志（`sys_log`）
- 题目与知识点为多对多关联（`question_knowledge_point`），诊断按多知识点聚合
- 未引入 Redis：单机部署、数据量小，MySQL 足够；登录态使用无状态 JWT
