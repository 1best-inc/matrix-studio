# 代码生成标记定义

## 概述

本文件定义代码生成阶段使用的所有标记（Annotations/Comments），用于标记需要后续处理的代码位置。

---

## 标记类型

### 1. PLAN-TASK（任务标记）

**用途**：标记需要实现业务逻辑的方法

**格式**：
```java
// PLAN-TASK: <任务描述>
//   [<序号>. <子任务描述>]...
// IMPLEMENTATION_REQUIRED
```

**示例**：
```java
@CommandHandler(desc = "创建订单")
public Order createOrder(CreateOrderCmd cmd) {
    // PLAN-TASK: 创建订单业务逻辑
    //   1. 将 Cmd 转换为领域对象
    //   2. 校验订单数据
    //   3. 调用外部服务
    //   4. 保存订单并发布事件
    // IMPLEMENTATION_REQUIRED
}
```

**语义**：
- `PLAN-TASK:` 后面是任务标题
- 缩进的数字列表是任务步骤（可选）
- `IMPLEMENTATION_REQUIRED` 表示该方法需要实现

---

### 2. TODO-OPTIONAL（可选实现标记）

**用途**：标记可选实现的方法或代码块

**格式**：
```java
// TODO-OPTIONAL: <描述>
// OPTIONAL_IMPLEMENTATION
```

**示例**：
```java
// TODO-OPTIONAL: 考虑添加缓存逻辑
// OPTIONAL_IMPLEMENTATION
```

---

### 3. DEPRECATED（废弃标记）

**用途**：标记已废弃的代码

**格式**：
```java
// DEPRECATED: <原因>
// REPLACEMENT: <替代方案>
```

**示例**：
```java
// DEPRECATED: 已迁移到新的支付服务
// REPLACEMENT: 使用 PaymentServiceV2
```

---

## 标记处理流程

```
┌─────────────────────────────────────────────────────────────┐
│                    标记处理流程                              │
├─────────────────────────────────────────────────────────────┤
│  1. 代码生成 → 插入标记（基于本定义）                         │
│  2. Agent 扫描 → GrepTool 搜索标记                           │
│  3. 任务识别 → 解析标记内容，创建任务清单                      │
│  4. 任务执行 → 填充实现代码                                  │
│  5. 标记清除 → 删除已完成任务的标记                           │
└─────────────────────────────────────────────────────────────┘
```

---

## 搜索模式

Agent 在处理时使用以下正则表达式搜索标记：

| 标记 | 搜索模式 |
|------|----------|
| PLAN-TASK | `//\s*PLAN-TASK:\s*(.+)` |
| TODO-OPTIONAL | `//\s*TODO-OPTIONAL:\s*(.+)` |
| DEPRECATED | `//\s*DEPRECATED:\s*(.+)` |

---

## 注意事项

1. **统一管理**：所有标记定义集中在此文件，不要在代码组件中重复定义
2. **语义清晰**：标记描述应简洁明了，说明需要做什么
3. **及时清理**：实现完成后应删除标记，避免遗留
4. **版本控制**：标记格式变更时需同步更新所有相关工具