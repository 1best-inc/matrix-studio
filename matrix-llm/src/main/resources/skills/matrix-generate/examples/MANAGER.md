# 业务管理器实现 - 示例代码

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderManager extends RepositorySupport<OrderMapper, OrderEntity> {
    private final OrderInfraConvertor convertor;
    private final ExcelParseWrapper parseWrapper;

    // 查找订单
    public OrderEntity findBy(String tenantCode, String orderCode) {
        Weekend<OrderEntity> weekend = Weekend.of(OrderEntity.class);
        weekend.weekendCriteria()
                .andEqualTo(OrderEntity::getTenantCode, tenantCode)
                .andEqualTo(OrderEntity::getOrderCode, orderCode);
        return findOneByExample(weekend);
    }

    // 解析oss中订单excel
    public ExcelOrderModel parseOrderExcel(String dfsFileName) {
        return parseWrapper.parse(dfsFileName);
    }
}
```