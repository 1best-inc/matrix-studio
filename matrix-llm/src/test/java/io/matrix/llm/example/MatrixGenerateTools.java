package io.matrix.llm.example;

import dev.langchain4j.agent.tool.Tool;

import java.io.Serializable;
import java.util.List;

public class MatrixGenerateTools {

    public record DomainSpec(String name, String description, List<FieldSpec> fields, List<MethodSpec> methods,
                             List<DomainSpec> domains) implements Serializable {
    }

    public record FieldSpec(String description, String sign) implements Serializable {
    }

    public record MethodSpec(String methodType, String description, String sign) implements Serializable {
    }

    public record GenerateCtx(MethodSpec method, List<String> bizSteps, DomainSpec currentDomain, List<DomainSpec> relatedDomains) implements Serializable {
    }

    @Tool("提供业务方法生成上下文")
    public GenerateCtx getGenerateCtx() {
        MethodSpec method = new MethodSpec("应用服务方法", "取消订单", "void cancelOrderLine(CancelOrderLineCmd cmd)");
        return new GenerateCtx(method, bizSteps(), currentDomain(), relatedDomains());
    }

    private List<String> bizSteps() {
        return List.of(
                "1.校验是否可以取消",
                "1.1 查询订单是否存在",
                "1.2 订单未支付，不存在支付和交易 直接更新状态",
                "2.1. 查询须要退款的账单",
                "2.2. 创建退款账单",
                "2.3. 退款",
                "3.取消订单");
    }

    private DomainSpec currentDomain() {
        List<FieldSpec> fields = List.of();
        List<MethodSpec> methods = List.of(
                new MethodSpec("领域服务方法", "检查是否可以取消订单", "boolean checkCanCancel(String tenantCode, String orderLineCode, boolean cancelByLogistics, String userCode"),
                new MethodSpec("领域服务方法", "查找订单行", "OrderLine findOrderLine(String tenantCode, String orderLineCode)"),
                new MethodSpec("领域服务方法", "取消订单行", "OrderLine cancelOrderLine(CancelOrderLineCmd cmd, OrderLine orderLine)")
        );
        List<DomainSpec> domains = List.of(
                new DomainSpec("OrderLine", "订单行", List.of(), List.of(), List.of())
        );

        return new DomainSpec("Order", "订单域名", fields, methods, domains);
    }

    private List<DomainSpec> relatedDomains() {
        List<FieldSpec> invFields = List.of();
        List<MethodSpec> invMethods = List.of(
                new MethodSpec("领域服务方法", "查询须退款的账单行", "List<InvoiceLine> listRefundRequired(String tenantCode, List<String> orderLineCodes)"),
                new MethodSpec("领域服务方法", "创建退款账单", "List<Invoice> refund(List<InvoiceLine> invoiceLines, HasTransactor hasTransactor)")
        );
        List<DomainSpec> invDomains = List.of();
        DomainSpec invoice = new DomainSpec("Invoice", "账单域", invFields, invMethods, invDomains);

        List<FieldSpec> payFields = List.of();
        List<MethodSpec> payMethods = List.of(
                new MethodSpec("领域服务方法", "创建退款支付单", "List<Payment> refund(List<Invoice> refundInvoices, HasTransactor hasTransactor)")
        );
        List<DomainSpec> payDomains = List.of();
        DomainSpec payment = new DomainSpec("Payment", "支付域", payFields, payMethods, payDomains);

        return List.of(invoice, payment);
    }
}
