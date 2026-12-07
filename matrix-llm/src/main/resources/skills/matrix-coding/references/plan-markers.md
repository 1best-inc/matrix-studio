# PLAN-TASK 标记定义

## 标记格式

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

## 标记类型

| 标记 | 用途 | 搜索模式 |
|------|------|----------|
| `PLAN-TASK` | 标记需要实现的业务逻辑 | `// PLAN-TASK:` |
| `IMPLEMENTATION_REQUIRED` | 实现标记 | `// IMPLEMENTATION_REQUIRED` |
| `TODO-OPTIONAL` | 标记可选实现的代码块 | `// TODO-OPTIONAL:` |
| `DEPRECATED` | 标记已废弃的代码 | `// DEPRECATED:` |

## 工具使用

### 扫描任务

使用 `grep` 工具搜索 PLAN-TASK 标记：
- **pattern**: `// PLAN-TASK:`
- **include**: `*.java`

### 标记清理

实现完成后，删除以下标记：
- `// PLAN-TASK: ...` 及其后续的步骤注释
- `// IMPLEMENTATION_REQUIRED`