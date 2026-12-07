# 领域服务 - 方法示例代码

## 1. 命令处理器

```java
@CommandHandler(desc = "创建订单")
public Order createOrder(CreateOrderCmd cmd) {
    Order order = orderDomainConvertor.toOrder(cmd);
    validate(order, v -> {
        // 订单行运费验证
        v.onEach(order.getLines(), new FreightValidator(quoteClient));
    });
    // 找到对应供应商Client
    ExecutionUtil.executeFirst(SupplierClient.class, supplierClient -> {
        order.create(supplierClient, cmd.getLogisticsBrand());
    }, OrderExtPts.SUPPLIER_CLIENT.nodes(cmd.getLogisticsBrand()));
    if (null == cmd.getTotalAmount() || cmd.getTotalAmount().compareTo(order.getTotalAmount()) != 0) {
        throw new RuntimeException("订单金额不正确");
    }
    repository.save(order, cmd);
    return order;
}
```
## 2. 领域方法（参数不是Command）

```java
@DomainMethod(desc = "通知供应商已支付")
public void notifySupplier(String tenantCode, String orderLineCode) {
    // 查履约
    Fulfillment fulfillment = repository.findFulfillment(tenantCode, orderLineCode);
    // 找到对应供应商Client
    ExecutionUtil.executeFirst(SupplierClient.class, supplierClient -> {
        // 通知供应商
        supplierClient.notifyPayment(fulfillment);
    }, OrderExtPts.SUPPLIER_CLIENT.nodes(fulfillment.getBrand()));
    // 补运费成功 更新订单行状态
    OrderLine orderLine = new OrderLine();
    orderLine.setOrderStatus(OrderStatus.PAY_DIFF_SUCCESS);
    orderLine.setLineCode(orderLineCode);
    repository.updateLine(orderLine, null);
}
```
