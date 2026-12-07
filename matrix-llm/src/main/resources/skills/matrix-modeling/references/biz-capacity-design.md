# Matrix 业务能力设计规范 v1.0

## 目录
- [概述](#概述)
- [核心设计原则](#核心设计原则)
  - [1. 复用原则](#1-复用原则-)
  - [2. 编排原则](#2-编排原则-)
  - [3. 单一职责原则](#3-单一职责原则-)
  - [4. 命名规范原则](#4-命名规范原则-)
  - [5. 能力与服务分离原则](#5-能力与服务分离原则-)
- [业务能力定义格式](#业务能力定义格式)
- [总结](#总结)

---

## 概述

本规范中的“业务能力”泛指将领域/应用服务适配给不同驱动源的能力单元。根据驱动源不同，分为：
- **API 业务能力** (`@BizCapacityApi`)：面向前端/BFF，由用户请求驱动。
- **事件消费能力** (`@DomainEventConsumer`)：面向后台/BG，由领域事件驱动。
- **定时任务能力** (`@JobProcessor`)：面向后台/BG，由定时器驱动。

它们都位于适配层，遵循同样的“只做适配，不写业务逻辑”原则。

---

## 核心设计原则

### 1. 复用原则 ⭐

**核心思想**：能不新增则不新增，从上到下进行复用。

**原则说明**：
- **领域模型优先**：业务能力的请求/响应结构应优先复用领域层已定义的模型（聚合根、实体、值对象）
- **避免重复定义**：禁止为每个能力创建扁平的专用模型
- **组合而非平铺**：应通过组合已有领域模型形成立体结构
- **最小扩展**：只有在领域模型无法满足特殊需求时，才创建专用数据结构

**复用层次**：
```
领域模型层 → 业务能力层
    ↓
  直接复用
```

### 2. 编排原则 ⭐

**核心思想**：业务能力返回复杂数据结构时，应使用模型对应的立体结构，不需要给每个能力拆成平板的模型。

**原则说明**：
- **保持层次结构**：请求/响应应保持领域模型的天然层次结构
- **支持嵌套引用**：允许嵌套引用领域模型，形成树形结构
- **拒绝扁平化**：避免为了简化而将嵌套对象的字段平铺到顶层

**结构对比**：
| 方式 | 描述 |
|------|------|
| ✅ 立体结构 | `OrderDetailResp { Order order; array<Fulfillment> fulfillments; }` |
| ❌ 扁平化 | `OrderDetailResp { string orderCode; string fulfillmentCode; ... }` |

### 3. 单一职责原则 ⭐

**核心思想**：每个业务能力方法只负责一个业务操作。

**原则说明**：
- **查询与命令分离**：查询方法只做查询，不修改数据
- **职责边界清晰**：命令方法只做修改，不返回大量数据
- **避免方法臃肿**：一个方法不应同时处理多个不相关的业务逻辑

| 适配层协议 | 可用方法注解 | 说明 |
|----------|------------|------|
| `@BizCapacityApi` | `@ApiQuery`, `@ApiMutation` | 同步读写操作 |
| `@DomainEventConsumer` | `@EventHandler` | 事件处理 |
| `@JobProcessor` | `@Scheduler` | 定时执行 |
| **所有适配层** | `@ApiConnect` | 声明委托目标 |

**方法分类**：

| 类型 | 前缀 | 职责 |
|------|------|------|
| 查询方法 | `find`, `page`, `count`, `get` | 仅查询数据 |
| 命令方法 | `create`, `update`, `delete`, `cancel`, `fulfill` | 仅修改数据 |

### 4. 命名规范原则 ⭐

**核心思想**：统一的命名风格，提高可读性和可维护性。

**命名规则**：
- **请求参数**：`{Action}{Domain}Req`，如 `PageOrderLineReq`、`FindOrderReq`
- **响应结果**：`{Action}{Domain}Resp`，如 `PageOrderLineResp`、`FindOrderResp`
- **查询方法**：使用 `find`, `page`, `count`, `get` 前缀
- **命令方法**：使用 `create`, `update`, `delete`, `cancel`, `fulfill` 前缀
- **协议名称**：`{Domain}Capacity`，如 `OrderCapacity`

### 5. 能力与服务分离原则 ⭐

**核心思想**：业务能力是领域服务与应用服务的“外观”，只做适配与组合，不包含业务逻辑。

**服务与能力的区别**：

| 维度 | 领域服务 / 应用服务 | 业务能力 (BizCapacityApi) |
|------|-------------------|--------------------------|
| **定位** | 封装业务规则、领域逻辑 | 为前端/二方提供接口适配 |
| **所处层** | 领域层 / 应用层 | 接口适配层 |
| **包含内容** | 领域对象、领域方法、状态机 | 请求/响应结构、能力方法签名 |
| **是否包含逻辑** | 是，包含核心业务逻辑 | 否，不编写任何业务逻辑 |
| **复用对象** | 领域对象直接被复用 | 复用领域服务的入参/出参结构 |
| **变化原因** | 业务规则变化 | 前端页面需求变化、渠道适配 |
| **方法注解** | `@ApiQuery`, `@ApiMutation`, `@ApiConnect` |

**能力设计约束**：
- 能力方法**不得**实现业务规则，只能编排领域服务方法
- 能力响应对象**必须**是领域对象的组合/视图，不得定义新的业务字段
- 能力层**不处理**异常逻辑，异常由领域层统一处理并透传
- 使用 `@ApiConnect` 声明委托关系，支持方法级（主流程）和字段级（子数据填充）两种模式

---

## 业务能力定义格式

在 AVDL 文件中，使用 `---` 分隔符开辟独立的 `BizCapacityApi` 空间：

```avdl
---
@namespace("com.example.order.capacity")
@BizCapacityApi({"name":"订单业务能力"})
protocol OrderBizCapacity {
    record PageOrderReq {
        int type;
        int page;
        int size;
    }
    
    record PageOrderResp {
        array<Order> data;
        int total;
        int page;
        int size;
    }

    @ApiQuery({"name":"分页查询订单"})
    @ApiConnect({"target":"OrderService.pageOrder"})
    PageOrderResp pageOrder(PageOrderReq req);

    # 1+N 动态编排示例
    record FindOrderDetailResp {
        Order order;
        @ApiConnect({"target":"FulfillmentService.findByOrderId"})
        array<Fulfillment> fulfillments;
        @ApiConnect({"target":"InvoiceService.findByOrderId"})
        array<Invoice> invoices;
    }

    @ApiQuery({"name":"查询订单详情"})
    @ApiConnect({"target":"OrderService.getOrder"})
    FindOrderDetailResp findOrderDetail(FindOrderDetailReq req);
}
```

---

## 总结

| 原则 | 核心要点 |
|------|---------|
| **复用原则** | 优先复用领域模型，避免重复定义 |
| **编排原则** | 保持立体结构，不扁平化数据 |
| **单一职责** | 一个方法只做一件事 |
| **命名规范** | 统一的命名风格 |
