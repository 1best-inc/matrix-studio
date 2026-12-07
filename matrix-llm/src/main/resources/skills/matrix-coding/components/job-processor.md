# Job Processor 使用指南

## 使用场景

- 定时清理数据
- 定时同步外部系统
- 定时生成报表
- 超时订单处理

## 使用方式

### @JobProcessor + @Scheduler

```java
@Slf4j
@Component
@RequiredArgsConstructor
@JobProcessor(domain = "Order")
public class OrderCancelJobProcessor {
    private final OrderAppService orderAppService;

    @Scheduler(name = "order-cancel-job", cron = "0 */5 * * * ?")
    public void execute() {
        log.info("开始执行订单自动取消任务");
        orderAppService.cancelExpiredOrders();
        log.info("订单自动取消任务执行完成");
    }
}
```

### @Scheduled（Spring 原生）

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCancelJobProcessor {
    private final OrderAppService orderAppService;

    @Scheduled(cron = "0 */5 * * * ?")
    public void execute() {
        log.info("开始执行订单自动取消任务");
        orderAppService.cancelExpiredOrders();
        log.info("订单自动取消任务执行完成");
    }
}
```

## Cron 表达式

| 表达式 | 说明 |
|--------|------|
| `0 */5 * * * ?` | 每 5 分钟执行一次 |
| `0 0 * * * ?` | 每小时执行一次 |
| `0 0 2 * * ?` | 每天凌晨 2 点执行 |
| `0 0 2 ? * MON` | 每周一凌晨 2 点执行 |
| `0 0 2 1 * ?` | 每月 1 号凌晨 2 点执行 |

## 关键要点

1. **JobProcessor 只负责调度**：不编写业务逻辑，调用 AppService
2. **跨聚合使用事务**：AppService 方法标注 `@MultiTransactional`
3. **Cron 表达式合理**：不要过于频繁（建议最小间隔 5 分钟）
4. **日志记录**：记录任务开始、结束、异常信息