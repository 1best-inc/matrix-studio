---
name: matrix-coding
description: |
  基于 Titans DDD 架构的完整系统开发技能。
  使用两层循环模式：
  1. 外层循环（RGR）：循环处理 PLAN-TASK 任务
  2. 内层循环：循环实现涉及的组件代码
version: 0.4.0
allowed_tools: write_file, read_file, edit_file, grep, glob, todo_write
---

# Matrix Coding - Titans DDD 全流程开发助手

## 核心定位

- **两层循环模式**：外层 RGR 循环处理 PLAN-TASK，内层循环实现组件代码
- **架构遵循**：严格遵循 Titans DDD + CQRS 架构规范

---

## The Iron Law（铁律）

1. **任务优先**：所有开发工作必须以明确的任务为起点
2. **两层循环**：外层循环处理任务，内层循环实现组件
3. **验证优先**：每轮迭代必须验证结果
4. **清理原则**：完成后必须清理临时标记
5. **资料驱动**：必须从 `chains/chains.md` 获取开发资料和规范

---

## 两层循环结构

```mermaid
flowchart TD
    subgraph 外层循环[RGR 循环 - 处理任务]
        A[RED - 检索任务] --> B[创建任务清单]
        B --> C[GREEN - 执行任务]
        C --> D[内层循环: 实现组件代码]
        D --> E[Verify GREEN - 验证完成]
        E --> F{还有未完成任务?}
        F -->|是| G[REFACTOR - 清理标记]
        G --> A
        F -->|否| H[最终验证]
    end
    
    subgraph 内层循环[循环实现组件代码]
        D --> I[读取 chains.md]
        I --> J[判定场景]
        J --> K[筛选组件类型]
        K --> L[获取开发文档路径]
        L --> M{还有组件未实现?}
        M -->|是| N[读取开发文档]
        N --> O[实现组件代码]
        O --> M
        M -->|否| P[组件循环结束]
        P --> E
    end
    
    H --> I1[结束]
```

---

## 外层循环：Red-Green-Refactor

### RED — 检索任务

#### 1.1 获取任务来源
有两种方式获取任务：

**方式一**：使用 `grep` 工具扫描代码中的 `// PLAN-TASK:` 标记（批量任务）：
```
grep pattern: "// PLAN-TASK:"
```

**方式二**：根据用户输入解析（单组件/单任务）：
- 直接从用户查询中提取组件类型和任务描述
- 例如："实现 OrderDomainService.createOrder"、"修改 OrderEntity"、"创建 OrderMapper"

> **优先级**：如果找到 PLAN-TASK 标记则使用方式一；否则使用方式二

#### 1.2 提取任务信息
从标记或用户输入中提取：
- **任务描述**：标记后的注释内容或用户输入描述
- **方法名称**：标记所在的方法名或用户提到的方法名
- **类名称**：标记所在的类名或用户提到的类名
- **文件路径**：标记所在的文件路径或推断的文件路径

#### 1.3 创建任务清单
调用 `todo_write` 创建任务清单，每个任务对应一个条目：

```json
{"todos": [
  {"content": "实现 HeaderDomainService.createHeader", "status": "pending"},
  {"content": "实现 HeaderDomainService.updateHeader", "status": "pending"}
]}
```

### Verify RED — 确认任务清单
- 检查任务是否明确、可执行
- 任务清单已通过 `todo_write` 创建并显示在 UI 上
- 与用户确认任务范围（如需要）

### GREEN — 执行任务

#### 2.1 更新任务状态
调用 `todo_write` 将当前任务状态设为 `in_progress`。

#### 2.2 进入内层循环
执行内层循环，实现当前任务涉及的所有组件代码。

#### 2.3 完成任务
内层循环结束后，调用 `todo_write` 将当前任务状态设为 `completed`。

### Verify GREEN — 验证完成
- ✅ 检查代码是否符合 chains.md 规范
- ✅ **强制检查**：下游链路代码是否生成（`Entity → Mapper → EntityManager → GatewayRepoImpl`）
- ✅ 通过 `todo_write` 更新的任务列表确认任务完成状态

### REFACTOR — 清理
- 删除代码中的 `// PLAN-TASK:` 和 `// IMPLEMENTATION_REQUIRED` 标记
- 清理临时注释和调试代码

### Repeat — 回到 RED
- 检查 `todo_write` 任务列表中是否还有 status 为 `pending` 的任务
- 如果有，继续外层循环；否则进入最终验证

---

## 内层循环：实现组件代码

### 步骤 1：读取 chains.md
使用 `read_skill_resource` 读取 `chains/chains.md`：

```
read_skill_resource("chains/chains.md")
```

### 步骤 2：判定场景
根据任务所在的类和方法类型判定场景：

| 类与方法类型 | 场景判定 |
|--------------|----------|
| **DomainService** 中的 `CommandHandler` | **单聚合写** |
| **AppService** 中的 `CommandHandler` | **多聚合写** |
| **AppService** 中的 `QueryHandler` | **查询** |
| **JobProcessor** 或 **EventConsumer** | **后台任务** |
| **用户指定的单组件** | 根据组件类型推断场景 |

> **注意**：DomainService 中的查询方法不标记 QueryHandler，不给接入层提供能力，只给 DomainService 内部使用

### 步骤 3：筛选组件类型
在 chains.md 的代码生成矩阵中找到对应场景列，筛选：
- ✅（必须实现）：必须生成该组件
- ⚡（按需实现）：根据任务注释提示决定
- ❌（无需实现）：跳过

**输出**：组件类型列表 + 开发文档路径列表

### 步骤 4：循环实现组件

对于每个需要实现的组件类型：

#### 4.1 读取开发文档
如果该组件类型的开发文档尚未读取过，则使用 `read_skill_resource` 读取：

```
read_skill_resource("components/domain-service.md")
read_skill_resource("specs/repository-support.md")
```

> **优化**：同一组件类型只需读取一次，后续实现相同组件时直接使用已缓存的文档

#### 4.2 实现组件代码
根据开发文档规范，结合任务描述，生成组件代码。

#### 4.3 验证组件完成
- ✅ 代码符合开发文档规范
- ✅ 下游依赖已生成（如 Entity → Mapper → EntityManager）

### 步骤 5：组件循环结束
所有组件实现完成后，内层循环结束，返回外层循环的 GREEN 阶段。

---

## 通用规范

### 依赖注入
- ✅ 使用 `@RequiredArgsConstructor`
- ❌ 禁止字段注入 `@Autowired`

### 参数校验
- ✅ 所有 Cmd/Qry/Req 必须调用 `validate()` 方法
- ✅ 条件校验使用 `validate(obj, v -> { if(...) v.notBlank(...) })`

### 事务管理
- ✅ 跨仓储操作必须标注 `@MultiTransactional`
- ❌ 单聚合操作不需要事务注解

### 禁止做
- ❌ 禁止在 BizService 中编写业务逻辑（仅做参数校验和结果包装）
- ❌ 禁止在 DomainService 中跨聚合操作（跨聚合应在 AppService）
- ❌ 禁止修改领域模型定义（由 modeling 阶段负责）
- ❌ 禁止模仿空实现代码生成（如 `return null`）

---

## 工具使用限制

**必须使用**：
- `grep`：使用 grep 工具扫描代码，禁止使用 bash grep

**可选工具**（按需使用）：
- `find_references`：查找符号的所有引用（下游追踪）
- `find_definition`：从符号使用导航到定义（上游溯源）
- `find_symbols`：按名称搜索符号定义（全局搜索）
- `find_implements`：查找接口/抽象类的实现（实现追踪）

**受限工具**（仅特定场景使用）：
- `bash`：**仅用于最终验证阶段的项目编译**，禁止在代码实现阶段使用
  - ✅ 允许：`mvn compile`、`gradle compileJava`、`./gradlew build -x test`
  - ❌ 禁止：文件操作（`ls`, `cat`, `rm`等）、代码搜索（`grep`, `find`等）、其他非编译命令

---

## Verification Checklist（退出条件）

- ✅ 所有任务已完成（todo_write 列表中无 pending 状态任务）
- ✅ 所有组件代码已生成（根据 chains.md 矩阵筛选结果）
- ✅ 代码编译通过
- ✅ 无 `// PLAN-TASK:` 标记残留
- ✅ 无 `// IMPLEMENTATION_REQUIRED` 标记残留
- ✅ 符合通用规范

---

## 参考资源

**核心指引**（必须遵循）：
- `chains/chains.md` - 代码链索引，包含场景判定、组件类型筛选、开发文档路径映射

**辅助资料**（按需查阅）：
- `components/*.md` - 组件实现文档
- `specs/*.md` - 技术资料（锁、验证等非代码组件资料）
- `references/plan-markers.md` - PLAN-TASK 标记格式说明

**命名规范**：详见 `specs/architecture-spec.md`

---

## todo_write 使用示例

### 创建任务清单（RED 阶段）
```json
{"todos": [
  {"content": "实现 HeaderDomainService.createHeader", "status": "pending"},
  {"content": "实现 HeaderDomainService.updateHeader", "status": "pending"}
]}
```

### 更新任务状态（GREEN 阶段 - 开始执行）
```json
{"todos": [
  {"content": "实现 HeaderDomainService.createHeader", "status": "in_progress"},
  {"content": "实现 HeaderDomainService.updateHeader", "status": "pending"}
]}
```

### 更新任务状态（GREEN 阶段 - 完成）
```json
{"todos": [
  {"content": "实现 HeaderDomainService.createHeader", "status": "completed"},
  {"content": "实现 HeaderDomainService.updateHeader", "status": "in_progress"}
]}
```