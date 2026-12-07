# 应用服务 - 方法示例代码

## 1. 命令处理器

```java
@CommandHandler(desc = "创建订单")
public Payment createOrder(CreateOrderCmd cmd) {
    // 1.创建订单
    Order order = orderDomainService.createOrder(cmd);
    // 2.创建账单
    List<Invoice> invoices = invoiceDomainService.createInvoices(order, cmd);
    // 3.支付（创建支付生成支付串）
    return paymentDomainService.pay(invoices, cmd, cmd.getPayMethod());
}
```

## 2. 查询处理器

```java
@QueryHandler(desc = "分页查订单行")
public Pagination<OrderLineModel> pageOrderLine(PageOrderLineQry qry) {
    // 查订单行
    Pagination<OrderLineModel> orderLineModels = orderLineManager.pageOrderLine(qry);
    if (CollectionUtils.isEmpty(orderLineModels.getData())) {
        return orderLineModels;
    }
    // 补充是否可取消
    fillCanCancel(orderLineModels.getData());
    // 补充寄件码
    fillPageQRCode(orderLineModels.getData(), qry.getTransactor().getOpenId());
    return orderLineModels;
}
```

## 3. 事件处理器

```java
@EventHandler(desc = "处理订单履约事件")
public void handleFulfillEvt(OrderFulfillEvt evt) {
    OrderFulfillmentEvt fulfillmentEvt = orderDomainService.fulfill(evt.getLogisticsBrandCode(), evt.getTag(), evt.getJson());
    if (fulfillmentEvt == null) {
        return;
    }
    switch (fulfillmentEvt.getAction()) {
        // 已揽件
        case PICKED:
            OrderLine orderLine = orderDomainService.findOrderLine(fulfillmentEvt.getTenantCode(), fulfillmentEvt.getOrderLineCode());
            if (orderLine.needFillFreight()) {
                // 运费少补
                fillFreight(orderLine);
            } else if (orderLine.needReturnFreight()) {
                // 运费多退
                returnFreight(orderLine);
            } else {
                // 通知供应商
                orderDomainService.notifySupplier(fulfillmentEvt.getTenantCode(), fulfillmentEvt.getOrderLineCode());
            }
            break;
        // 已取消
        case CANCELLED:
            CancelOrderLineCmd cmd = orderAppConvertor.toCancelOrderLineCmd(fulfillmentEvt.getFulfillment());
            cmd.setTransactor(fulfillmentEvt.getTransactor());
            this.cancelOrderLine(cmd);
            // 更新履约状态
            orderDomainService.cancelFulfillment(fulfillmentEvt.getTenantCode(), fulfillmentEvt.getOrderLineCode());
            break;
        // 已签收
        case FINISHED:
            orderDomainService.updateOrderLineStatus(fulfillmentEvt.getTenantCode(), fulfillmentEvt.getOrderLineCode(), OrderStatus.FINISH, null);
        default:
            break;
    }
}
```