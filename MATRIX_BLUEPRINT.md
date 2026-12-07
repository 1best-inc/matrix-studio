# Matrix 生态蓝图

> **Status**: Draft
> **Vision**: Abstract Upwards, Open Downwards.
> **Philosophy**: Constrained Intelligence (Framework Skeleton + AI Body).

---

## 1. 命名与定位 (Nomenclature & Identity)

为确保各端定位清晰，采用以下命名体系：

| 组件名称 | 英文定位 | 中文定位 | 核心职责 |
| :--- | :--- | :--- | :--- |
| **Matrix Devtools** | **Full-Lifecycle R&D Platform** | **全生命周期研发治理平台** | **管全域**。覆盖规划、设计、开发阶段。管理 Product, Project, Asset。提供在线建模、架构设计与 API 管理。 |
| **Matrix Studio** | **Intelligent Modeling Environment** | **智能建模工作台** | **造应用**。作为 IDE 插件，提供 .avdl 编辑、实时预览、代码生成、AI 辅助建模。 |
| **Matrix Engine** | **Core Parsing & Generation Engine** | **核心代码生成引擎** | **做底层**。负责 IDL 解析 (Antlr)、语义分析 (ASN)、代码生成 (Velocity)。 |

---

## 2. 核心理念 (Core Philosophy)

### 2.1 往上抽象 vs 往下放开 (Abstract Upwards, Open Downwards)
*   **Matrix Devtools (往上抽象)**: 像 Maven 一样**“简练统一”**。
    *   屏蔽实现细节，只管理抽象的业务模型 (Asset)。
    *   强制约束 (Constraint)，确保所有资产符合 DDD 规范。
*   **Matrix Studio (往下放开)**: 像 Gradle 一样**“极致灵活”**。
    *   允许开发者在本地代码中通过继承、重写来适配具体业务。
    *   生成的代码是标准的 Java 代码，不依赖黑盒 Runtime，开发者拥有完全控制权。

### 2.2 设计复用 大于 代码复用 (Design Reuse 大于 Code Reuse)
*   **现状**: 跨项目的代码复用（Jar 包）因业务细节差异而困难重重。
*   **解法**: 复用 **IDL (设计)** 而非 **Implementation (实现)**。
    *   Matrix Hub 存储通用的 "Order Aggregate" 设计。
    *   Matrix Studio 拉取设计，结合本地的 `archetype.yaml`，生成适配当前技术栈的代码。

### 2.3 框架约束下的智能生成 (Constrained Intelligence)
*   **Skeleton (Matrix)**: 架构骨架由 Matrix 严格生成，保证一致性。
*   **Body (AI)**: 业务逻辑与基础设施实现由 AI 填充，保证效率。

---

## 3. 全生命周期管理 (Lifecycle Management)

Matrix Hub 不仅仅是一个资产仓库，而是覆盖研发全生命周期的治理平台：

### 3.1 规划阶段 (Planning Phase)
*   **产品维护 (Product)**: 定义业务线与产品边界，分配团队成员与权限。
*   **项目维护 (Project)**: 管理工程项目的生命周期，绑定技术架构 (Archetype)。
*   **资产维护 (Asset)**: 沉淀核心业务资产，管理资产的版本、状态与依赖关系。

### 3.2 设计阶段 (Design Phase)
*   **领域建模 (Domain Modeling)**:
    *   **资产引入**: 从市场引入成熟的领域模型 (如 "电商交易套件")。
    *   **在线编辑**: 提供 Web 版 AVDL 编辑器，支持在线修改模型定义。
    *   **模型重构**: 支持在线重命名、移动、拆分领域对象，维护模型演进。
*   **架构设计 (Architecture)**: 可视化配置 Archetype，定义分层结构与生成规则。

### 3.3 开发阶段 (Development Phase)
*   **代码生成 (Code Generation)**:
    *   **云端生成**: 服务端生成代码包 (Zip)，供非 IDE 用户下载。
    *   **IDE 同步**: 与 Matrix Studio 联动，实时下发模型变更到本地工程。
*   **API 设计 (API Design)**: 基于领域服务自动生成 API 契约 (OpenAPI/GraphQL)，支持在线调试与 Mock。

### 3.4 运维阶段 (Operations Phase)
*   *(暂不涉及)*: 聚焦于研发侧治理，不介入 CI/CD 与运行时监控。

---

## 4. Matrix Hub 核心领域模型

Matrix Hub 作为资产治理的核心，管理以下领域对象：

### 4.1 顶层结构
*   **Product (产品)**: 业务线维度，如 "电商中台"。包含多个 Project。
*   **Project (项目)**: 工程实施维度。
    *   绑定一个 **Archetype** (技术架构)。
    *   引用多个 **Asset** (业务模块)。

### 4.2 资产定义 (Asset)
*   **Asset (资产)**: 最小复用单元。
    *   `kind`: DOMAIN_OBJECT, API, SERVICE, ENUM
    *   `content`: AVDL 文本
    *   `version`: 语义化版本号
*   **Suite (套件)**: 资产的逻辑集合，如 "交易中心套件" (包含 Order, Pay, Logistics)。
*   **Market (市场)**: 跨租户/跨产品的资产共享中心。

### 4.3 架构定义 (Archetype)
*   **Archetype (原型)**: 定义技术栈与分层结构。
    *   例如: "Spring Cloud Alibaba + MyBatis Plus" 版。
    *   包含: 代码模板 (Velocity), 生成规则 (Config)。

---

## 5. 协同工作流 (Workflow)

1.  **Plan (规划)**: 产品经理在 **Matrix Devtools** 创建 Product 与 Project，定义业务范围。
2.  **Design (设计)**: 架构师在 **Matrix Devtools** 引入基础资产 (User, Auth)，并在线编辑扩展模型。
3.  **Sync (同步)**: 开发人员在 **Matrix Studio** 拉取最新的项目模型设计。
4.  **Implement (实现)**: 在 IDE 中生成代码，并填充业务逻辑。
5.  **Refine (迭代)**: 随着业务发展，在 **Matrix Studio** 或 **Matrix Devtools** 发起模型重构，并同步更新。

---

## 6. 研发路线图与待办 (Roadmap & Todo)

### 6.1 Matrix Devtools (Web Platform)
**全生命周期治理平台，聚焦“管全域”与“设计复用”。**

*   **规划与管理 (Planning)**
    *   [ ] **租户与权限**: 多租户隔离，RBAC 权限管理，团队成员协作。
    *   [ ] **产品与项目**: Product/Project 的生命周期管理，技术架构 (Archetype) 绑定。
    *   [ ] **资产管理**: Asset 的 CRUD，支持语义化版本 (SemVer) 与依赖解析。
    *   [ ] **资产市场**: 公共资产 (Market) 的发布、搜索、分类与详情展示。

*   **在线设计 (Design)**
    *   [ ] **Web 编辑器**: 集成 Monaco Editor，支持 .avdl 语法高亮与在线编辑。
    *   [ ] **架构配置**: 可视化配置 Archetype (分层结构、生成规则)。
    *   [ ] **模型重构**: 支持在线对领域对象进行重命名、移动、拆分等重构操作。
    *   [ ] **API 管理**: 基于领域服务自动生成 API 契约 (OpenAPI)，支持在线 Mock。

*   **系统交互 (System)**
    *   [ ] **API 服务**: 提供 GraphQL/REST 接口供 Studio 调用 (`pullProject`, `pushAsset`)。

### 6.2 Matrix Studio (IDE Plugin)
**智能建模工作台，聚焦“造应用”与“开发体验”。**

*   **编辑器体验 (Editor)**
    *   [ ] **语言支持**: .avdl 文件的语法高亮、代码补全、跳转定义、错误提示 (LSP)。
    *   [ ] **实时预览**: 编辑 AVDL 时，实时分屏展示生成的 Java 类图或代码 Diff。
    *   [ ] **可视化辅助**: 提供 Context Map (限界上下文) 可视化视图。

*   **云端协同 (Sync)**
    *   [ ] **资产同步**: 实现 "Pull Project" (拉取设计) 和 "Push Asset" (推送资产) 功能。
    *   [ ] **冲突解决**: 处理本地修改与云端模型的合并冲突。

*   **AI 辅助 (AI Copilot)**
    *   [ ] **领域建模助手**: "Chat to AVDL"，通过自然语言生成领域模型。
    *   [ ] **逻辑填充**: 识别代码留白，自动填充算法逻辑或基础设施实现代码。

### 6.3 Matrix Engine (Core Engine)
**核心引擎，聚焦“做底层”与“能力支撑”。**

*   **核心解析 (Parsing)**
    *   [ ] **IDL 解析器**: 基于 Antlr4 完善 .avdl 语法定义，支持所有 DDD 注解。
    *   [ ] **语义分析 (ASN)**: 构建抽象语义树，实现类型检查、引用消解与语义验证。

*   **代码生成 (Generation)**
    *   [ ] **模板引擎**: 优化 Velocity 模板结构，支持 Strategy 模式加载不同 Archetype 模板。
    *   [ ] **应用编排**: 解析 `@Steps` 注解，生成 Application Service 的编排骨架代码。
    *   [ ] **增量生成**: 智能识别变更，仅更新受影响的文件，保留用户手写代码。

*   **逆向工程 (Reverse Engineering)**
    *   [ ] **Java to AVDL**: 扫描现有 Java 工程，提取 Entity/Service 定义，逆向生成 .avdl 资产。
