# 参数校验规范

## 校验原则

1. **优先使用注解**：Cmd、Qry 等入参优先使用 `validation-api` 注解进行声明式校验
2. **代码校验补充**：复杂业务规则、条件校验使用代码校验
3. **必须调用 validate**：即使没有自定义校验逻辑，也必须调用 `validate()` 方法

## 注解校验

使用 JSR-303/JSR-380 标准注解：

```java
public class CreateOrderCmd {
    
    @NotBlank(message = "订单号不能为空")
    @Size(max = 64, message = "订单号长度不能超过 64")
    private String orderCode;
    
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于 0")
    private BigDecimal amount;
}
```

**常用注解：**

| 注解 | 说明 | 适用类型 |
|------|------|----------|
| `@NotBlank` | 非空且长度 > 0 | String |
| `@NotNull` | 不能为 null | 所有类型 |
| `@NotEmpty` | 集合非空 | Collection |
| `@Size` | 字符串/集合长度范围 | String, Collection |
| `@DecimalMin/@DecimalMax` | 数值范围 | BigDecimal, Number |
| `@Pattern` | 正则匹配 | String |
| `@Min/@Max` | 整数范围 | Integer, Long |

## 代码校验

通过 `validate()` 方法的回调进行条件校验：

```java
validate(cmd, v -> {
    // 条件校验：企业类型抬头必须填写税号
    if (HeaderType.ENTERPRISE.equals(cmd.getTitleType())) {
        v.notBlank(cmd.getTaxId(), "企业类型抬头税号不能为空");
    }
    
    // 自定义业务规则
    if (cmd.getAmount().compareTo(BigDecimal.valueOf(10000)) > 0) {
        v.notBlank(cmd.getApprover(), "金额超过 1 万必须填写审批人");
    }
});
```

## validate 方法使用模式

### 模式一：仅注解校验（无回调）

即使没有自定义校验逻辑，也必须调用：

```java
public void handle(CreateOrderCmd cmd) {
    // 必须调用，触发注解校验
    validate(cmd, v -> {});
    
    // 业务逻辑...
}
```

### 模式二：注解校验 + 代码校验

```java
public void handle(UpdateOrderCmd cmd) {
    validate(cmd, v -> {
        // 条件校验
        if ("CANCELLED".equals(cmd.getStatus())) {
            v.notBlank(cmd.getCancelReason(), "取消订单必须填写取消原因");
        }
    });
    
    // 业务逻辑...
}
```

## ValidatorDelegate 方法速查

**通用格式**：`v.方法名 (值，"错误消息")`，均返回 `ValidatorDelegate` 支持链式调用

| 方法 | 说明 |
|------|------|
| `notBlank()` | 字符串非空校验 |
| `notNull()` | 对象非空校验 |
| `notEmpty()` | 集合非空校验 |
| `notExist()` / `exist()` | 存在性校验 |
| `equalTo()` / `notEqual()` | 相等校验 |
| `length()` | 长度校验 |
| `regex()` | 正则校验 |
| `range()` | 数值范围校验 |

## 注意事项

1. **校验时机**：在方法入口处立即校验，失败快速返回
2. **错误消息**：消息应清晰描述校验规则，便于定位问题
3. **异常处理**：`validate()` 抛出 `FluentValidateException`，由全局异常处理器统一处理
