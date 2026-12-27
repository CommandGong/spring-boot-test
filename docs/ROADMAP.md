# Personal Engineering Projects — Roadmap

更新：2026-12-18 | 状态：规划，持续更新 | 预计周期：约 6 个月（按验收推进，不是硬性截止日期）

## 1. 目标

基于现有 Spring Boot 登录项目，逐步构建两套独立应用，补足现代全栈、身份认证、Cloud、DevOps 和 AI Integration 的实践经验。最终形成可以在面试中演示、解释架构取舍、展示测试和部署证据的作品集，而不仅是 CRUD Demo。

目标岗位：Senior Backend Engineer / Senior Java Developer / Full-Stack Engineer / Cloud & AI-enabled Application Engineer。

## 2. 项目划分

| | Project #1 — Identity Service | Project #2 — Nutrition Tracker |
|---|---|---|
| 核心职责 | 统一身份认证、账户及权限管理、SSO | 每日食物记录、营养数据与历史查询 |
| Repository | `spring-boot-test`（现有） | 建议独立仓库 `nutrition-tracker`（待创建） |
| Frontend | 保留 Thymeleaf 管理和登录页面 | React + TypeScript + Vite |
| Backend | Java / Spring Boot / Spring Security | Java / Spring Boot REST API |
| Authentication | 标准 OAuth 2.0 / OpenID Connect（OIDC），方案待确认 | Project #1 对应的 OIDC Client；后端执行授权 |
| Database | 当前 MySQL；计划 PostgreSQL | PostgreSQL（本地 Docker 起步） |
| Deployment | Docker、GitHub Actions、AWS | Docker、GitHub Actions、AWS |
| AI | 暂不引入 | 后期接入 LLM，辅助食物记录解析 |

两个应用独立开发、测试及部署，使用不同数据库或独立 schema/账号，禁止业务应用直接读取身份服务的数据库。Project #1 可以通过 Spring Authorization Server 开展身份提供方学习，也可通过成熟 IdP（如 Keycloak）实现 SSO；最终方案需先评估安全、维护量和学习目标。不要自行发明认证协议。

```mermaid
flowchart LR
    U[User / Browser] --> F[React + TypeScript]
    F --> B[Nutrition Backend / BFF]
    B --> N[(Nutrition PostgreSQL)]
    B <-->|OIDC| I[Identity Provider / Project 1]
    I --> A[(Identity Database)]
    B -. optional .-> L[LLM API]
```

图中 BFF 是推荐候选方案：由后端处理 OIDC 和会话，浏览器使用安全 Cookie；也可评估 SPA Authorization Code + PKCE / Resource Server。先明确认证边界再实现。Project #1 若采用外部 IdP，则自身是身份管理/认证集成应用，而不必自行成为 IdP。

## 3. 当前起点（2026-12-18）

| 项目 | 状态 | 依据 |
|---|---|---|
| Java 17 / Spring Boot 3.2.5 / Maven | 已有配置 | `pom.xml` |
| 注册、登录、JWT Cookie/Bearer、用户列表、管理员接口 | 已有代码，待本轮运行验收 | `src/main/java`、README |
| 本地开发数据库 | 已配置 MySQL；MariaDB 不作为已验证基线 | `.devcontainer/compose.yml` 使用 `mysql:8.0` |
| Windows / GitHub Codespaces | 已有 Dev Container；用户此前报告 Codespaces 页面和 SQL 可以运行 | `.devcontainer/`、用户报告 |
| 自动化测试 | 已有 `AuthApiTest`、`PasswordEncoderTest`；尚未本轮执行 | `src/test/java` |
| Git 工作区 | 本轮检查时 `main` 分支无未提交改动 | `git status --short` |
| 跨应用标准 SSO | 待实现、验证 | 当前是共享 Cookie/JWT 的练习，不等同于标准 OIDC SSO |
| Project #2 / PostgreSQL / AWS / CI/CD / AI | 计划中 | 尚未验收 |

本次仅检查文件与 Git 状态，未运行 Maven、启动应用或连接数据库。旧版 2026-12-07 Roadmap 中的 Career Management Portal 和迁移现有 Thymeleaf 页面为 React 的设想，由本次双项目方向取代；原有文件保持不变。

## 4. 实施路线图

### Phase 1 — 工程基线与 Identity Service（第 1 个月） | P0

- [ ] 验证 Windows 和 Codespaces 可复现启动；更新 README、端口、环境变量说明、虚构测试数据。
- [ ] 跑现有测试，补充注册、登录失败、停用用户、普通/管理员权限、过期或无效 Token、登出测试。
- [ ] 审查 Cookie/CSRF、CORS、密码与密钥管理、日志中的个人信息；解决关键安全缺口。
- [ ] 评估 Java 21、受支持的 Spring Boot 版本及依赖升级；基于兼容性和测试逐步实施。
- [ ] 基于现有代码比较 Spring Authorization Server 与 Keycloak 等成熟方案，记录 ADR，并确认 OIDC Client/BFF 设计。

验收：项目能在干净开发环境启动；核心认证测试通过；标准 SSO 的设计和待办明确。尚未完成测试不得标为 Verified。

### Phase 2 — Project #2：React + TypeScript MVP（第 2 个月） | P0

- [ ] 创建独立仓库前确认名称和范围；使用 Vite + React + TypeScript，启用严格类型检查。
- [ ] 学习 components、props、hooks、表单、状态、路由、API types 和异步错误处理。
- [ ] 实现今日食物记录、餐次、食物数量与单位、可编辑的营养数据、删除和按日期查看历史。
- [ ] 使用可靠营养数据来源或手动输入的标签数据，展示来源和估算不确定性；不将记录工具设计为强制限制饮食的工具。
- [ ] 建立 Spring Boot REST API；用 PostgreSQL + Flyway 管理 Food / MealEntry / UserProfile 等实体。
- [ ] 使用 JUnit、MockMvc、Vitest 测试核心流程；前端验证和后端验证均不可省略。

验收：用户可以创建、修改、删除以及查询自己的饮食记录；准确处理单位和小数；刷新页面后数据仍存在；前端 typecheck/build 和后端测试通过。开发阶段只用虚构数据。

### Phase 3 — 连接两项目与标准 SSO（第 3 个月） | P0

- [ ] 实现所选标准 OIDC 方案：独立 Client ID、redirect URI、scope、issuer、签名校验、token/session 生命周期。
- [ ] Project #2 使用 Project #1 对应的统一身份提供方；以 issuer + subject 标识账户，不使用可修改的邮箱作为主键。
- [ ] 按用户身份隔离业务记录，验证越权访问、401/403、CSRF/CORS、登出和会话过期。
- [ ] 演示两套独立客户端登录，已有有效 IdP 会话时无需重复输入密码；区分 SSO 与 Single Logout。
- [ ] 编写 Playwright 端到端测试，记录认证流程和失败场景。

验收：两个独立 Client 可用同一 IdP 会话登录；用户无法访问他人饮食记录；关键安全测试与 E2E 通过。

### Phase 4 — PostgreSQL、Docker 与 CI（第 4 个月） | P1

- [ ] 将 Project #1 的 MySQL 数据层迁移到 PostgreSQL：审查 SQL 方言、字段类型、约束、索引和主键生成策略；引入 Flyway。
- [ ] 先在测试库建立 schema、迁移测试数据、对比记录与查询结果；准备备份和回滚，保留原数据库直到验收。
- [ ] 为两个项目建立 Dockerfile、本地 Compose、健康检查和环境配置，禁止将密钥或真实数据写入镜像/Git。
- [ ] 建立 GitHub Actions：PR 自动编译、测试、前端 typecheck、依赖/安全扫描、构建和发布版本化镜像。
- [ ] 学习 Testcontainers，补充真实 PostgreSQL 集成测试。

验收：两个项目能用 PostgreSQL 容器独立启动；CI 明确阻止失败构建；演示一次迁移验证及恢复流程。

### Phase 5 — AWS 与自动化部署（第 5 个月） | P1

- [ ] 比较 AWS EC2 / Lightsail / ECS、RDS PostgreSQL、网络和存储等候选部署方式，按个人项目预算选择；先估算成本，再经用户批准创建任何付费资源。
- [ ] 配置 IAM 最小权限、VPC/安全组、HTTPS 和 Secrets Management；数据库不直接暴露公网。
- [ ] 将 React 静态页面及后端服务部署至 staging，按架构选择反向代理或静态托管。
- [ ] GitHub Actions 完成测试后自动部署 staging；生产部署保留人工审批；使用短期凭证或 OIDC federation，避免硬编码长期 AWS 密钥。
- [ ] 加入应用日志、Actuator health、监控、备份恢复、版本化发布和 rollback。
- [ ] 记录 AWS 预算、告警与资源清理步骤；可选 Terraform IaC。

验收：一次 Git 变更触发测试和 staging 部署；HTTPS 可访问；能演示错误构建阻断、应用回滚和数据库恢复；成本可控且有清理文档。

### Phase 6 — AI Integration 与作品集（第 6 个月） | P2

- [ ] 将自然语言饮食描述转为有 schema 的食物候选及数量；由用户确认后才写入数据库。
- [ ] 通过受限 tool/function 查询营养数据，明确数据来源；后端执行确定性计算，不让 LLM 直接生成权威营养数值或医疗建议。
- [ ] 建立结构化输出校验、模糊输入的澄清、超时、重试、fallback、速率和成本控制；禁止未经确认的写库/删除。
- [ ] 设计固定测试集，评估解析正确性、工具调用成功率、延迟与成本；防范 prompt injection、越权工具调用及敏感数据泄露。
- [ ] 可选：食物图片解析，仅产生待确认的估算，不直接保存。
- [ ] 完成双项目 README、系统架构图、ADR、OpenAPI、演示视频/截图、测试和 CI/CD 证据、真实简历素材。

验收：AI 能辅助录入并可由用户纠正；异常输入不会破坏记录；人工录入在 AI 不可用时仍可工作；可以解释模型、工具、后端、数据库如何协作。

## 5. 长期技术竞争力

| 优先级 | 能力 | 作品证据 |
|---|---|---|
| P0 | Java / Spring Boot / API / Security / System Design | 两个独立服务、SSO 演示、授权测试 |
| P0 | React + TypeScript | 可用 UI、严格类型、组件及 E2E 测试 |
| P1 | PostgreSQL / Docker / AWS / CI/CD | 数据库迁移、自动化上线、回滚和监控 |
| P1 | 工程质量与交付 | ADR、API contract、测试、日志、故障排查 |
| P2 | Applied AI / Agentic Engineering | 结构化输出、tool calling、评估和安全边界 |

保持 Java 后端和企业级现代化的既有积累，用 React/TypeScript、Cloud 和 AI 增加技术广度。优先掌握生产系统的设计、验证、安全和交付，而不是只追求 AI 生成代码速度。Python、Kubernetes、Kafka 等可在实际功能或职位需求出现后再加入，不阻塞 MVP。

## 6. 文档、执行与进度维护

- 本文件是两项目的主 Roadmap，使用 Git 版本管理；逐项打勾必须有代码或验证证据。后续计划变更保留原因和日期。
- README：项目介绍、运行步骤与 demo；`docs/adr/`：重要架构决策；GitHub Issues：拆分为半天到两天的具体任务；GitHub Projects（可选）：看板管理。
- 建议状态：`Planned` / `In progress` / `Implemented` / `Verified` / `Blocked`。每个任务注明验收方式；未执行测试不要声称已通过。
- 每轮让 Codex 检查实际源码和 Git 状态，选取一个小任务，提出变更范围，实施、测试并说明结果；不一次性重写项目。
- 两项目使用私人账号、设备网络与虚构数据；不使用雇主代码、凭据、客户数据或专有文档。不得未经批准创建/删除云资源、推送代码或改变 Git 历史。真实个人营养数据默认不进入日志、测试、公开 demo 或外部 AI。

### 下一轮（建议）

从 Phase 1 开始：先验证现有认证流程与测试，在当前源码基础上确认 OIDC 架构，再启动 Project #2。可以在 Phase 1 等待决策时并行学习 React/TypeScript，但不要因此提前创建大量云资源。

本计划中的第 2 项目名称、SSO 具体实现、BFF、AWS 服务和六个月节奏均为建议，并非已确认实施决定。
