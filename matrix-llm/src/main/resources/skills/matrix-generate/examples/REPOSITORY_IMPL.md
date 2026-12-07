# 仓储实现 - 示例代码

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class InvoiceInfraRepository implements InvoiceRepository {
    private final InvoiceInfraConvertor convertor;
    private final InvoiceManager manager;
    private final InvoiceLineManager lineManager;

    // 保存账单
    @Override
    public boolean save(Invoice invoice, HasTransactor hasTransactor) {
        log.info("Saving invoice: {}", invoice);
        InvoiceEntity entity = convertor.toInvoiceEntity(invoice);
        boolean success = manager.insertSelective(entity, hasTransactor);
        if (!success) {
            throw new RuntimeException("Failed to save invoice: " + invoice);
        }
        List<InvoiceLine> invoiceLines = invoice.getLines();
        List<InvoiceLineEntity> lineEntities = convertor.toInvoiceLineEntities(invoiceLines);
        success = lineManager.batchInsertSelective(lineEntities, hasTransactor);
        return success;
    }

    // 根据账单行查找账单
    @Override
    public Invoice findByOrderLine(String orderLineCode, SubjectType subjectType) {
        InvoiceEntity entity = manager.findByOrderLine(orderLineCode, subjectType);
        return convertor.toInvoice(entity);
    }
}
```