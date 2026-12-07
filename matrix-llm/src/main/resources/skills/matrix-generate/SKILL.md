---
name: matrix-generate
description: 根据 AVDL 领域模型生成完整的代码骨架，并对非 CRUD 的领域服务/应用服务方法进行填充生成，最终编译调试通过。
version: 0.8.0
allowed_tools: gen_by_avdl, read_file, write_file, edit_file, ask_user_question
---

# Matrix 代码生成助手

本技能用于根据 AVDL 领域模型生成完整的后端代码，并对非 CRUD 方法进行智能填充。

## 核心流程

```
AVDL 建模 → 代码骨架生成 → 非CRUD方法填充 → 编译调试 → 完成
```

## 功能定位

| 阶段 | 职责 | 工具 |
|------|------|------|
| **代码骨架生成** | 根据 AVDL 生成实体、命令、查询、服务接口等基础代码 | `gen_by_avdl` |
| **方法体填充** | 对领域服务/应用服务的非 CRUD 方法进行实现 | AI + `edit_file` |

## 调用流程

### 1. 准备阶段
- 获取 AVDL 文件路径（必填）
- 获取目标项目的基础包名（必填）
- 获取工作目录（可选，默认项目根目录）

### 2. 代码骨架生成
调用 `gen_by_avdl` 工具生成代码：
```
gen_by_avdl(avdlPath, basePackage, workingDir)
```

### 3. 非 CRUD 方法识别
分析生成的代码，识别需要填充的方法：
- ✅ 领域服务方法（如 `createOrder`, `cancelOrder`）
- ✅ 应用服务方法（如 `handleFulfillEvt`, `handlePaymentFinished`）
- ❌ CRUD 方法（由框架自动生成，无需填充）

### 4. 方法体智能填充
对于每个非 CRUD 方法：
1. 读取方法所在文件
2. 分析 AVDL 中的业务步骤描述（`steps` 属性）
3. 根据业务步骤生成方法体代码
4. 使用 `edit_file` 工具写入

### 5. 编译调试
- 执行 `./gradlew compileJava` 编译项目
- 分析编译错误
- 自动修复或询问用户如何处理

## 方法体填充参考示例

AI 在填充非 CRUD 方法逻辑时，参考以下代码示例文件：

| 类型 | 示例文件 | 说明 |
|------|----------|------|
| 领域服务 | examples/DOMAIN_SERVICE.md | 领域服务方法实现示例 |
| 应用服务 | examples/APPLICATION_SERVICE.md | 应用服务方法实现示例 |
| Manager | examples/MANAGER.md | 数据访问层方法实现示例 |
| 仓储实现 | examples/REPOSITORY_IMPL.md | 仓储实现示例 |

## 方法体填充规则

### 领域服务方法
- 负责加载/变更聚合、校验、调用 Gateway、持久化与事件产生
- 输入：Command 对象
- 输出：领域对象或操作结果

### 应用服务方法
- 负责编排多个 DomainService/跨聚合流程
- Query 直接委派 Manager
- 输入：Command/Query 对象
- 输出：业务响应或 VO

### 填充依据
- AVDL 中的 `steps` 属性（业务步骤描述）
- 领域模型结构
- 已有方法签名

## 规范参考
- 架构规范总览：[references/architecture-overview.md](references/architecture-overview.md)
- 分层与文件类型：[references/layers-overview.md](references/layers-overview.md)
- 编码惯用法介绍：[references/tooling-guidelines.md](references/tooling-guidelines.md)
- 代码生成标记定义：[references/mark-definitions.md](references/mark-definitions.md)

## 代码示例
- 应用服务方法示例：[examples/APPLICATION_SERVICE.md](examples/APPLICATION_SERVICE.md)
- 领域服务方法示例：[examples/DOMAIN_SERVICE.md](examples/DOMAIN_SERVICE.md)
- Manager 示例：[examples/MANAGER.md](examples/MANAGER.md)
- 仓储实现示例：[examples/REPOSITORY_IMPL.md](examples/REPOSITORY_IMPL.md)

## Guardrails

**只做代码生成与填充：**
- ✅ 根据 AVDL 生成代码骨架
- ✅ 填充非 CRUD 方法体
- ✅ 编译调试与错误修复
- ❌ 不修改业务需求
- ❌ 不修改领域模型定义
- ❌ 不创建测试代码（暂未实现）

**代码质量约束：**
- 遵循 Matrix 框架代码规范
- 使用 Lombok 注解简化代码
- 方法体必须通过编译
- 异常处理符合框架约定
