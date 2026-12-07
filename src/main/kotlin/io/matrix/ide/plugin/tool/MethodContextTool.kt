package io.matrix.ide.plugin.tool

import dev.langchain4j.agent.tool.P
import dev.langchain4j.agent.tool.Tool
import io.matrix.llm.tools.ToolCommand
import io.matrix.llm.tools.ToolParams
import io.matrix.llm.tools.ToolReturn
import org.slf4j.LoggerFactory
import java.io.Serializable

data class FieldSpec(
    @P("字段描述")
    val description: String,
    @P("字段签名")
    val sign: String
) : Serializable

data class MethodSpec(
    @P("方法类型")
    val methodType: String,
    @P("方法描述")
    val description: String,
    @P("方法签名")
    val sign: String
) : Serializable

data class DomainSpec(
    @P("领域名称")
    val name: String,
    @P("领域描述")
    val description: String,
    @P("领域字段列表")
    val fields: List<FieldSpec>,
    @P("领域方法列表")
    val methods: List<MethodSpec>,
    @P("子领域列表")
    val domains: List<DomainSpec>
) : Serializable

data class MethodContextResult(
    @P("当前方法信息")
    val method: MethodSpec? = null,
    @P("业务步骤列表")
    val bizSteps: List<String>? = null,
    @P("当前领域信息")
    val currentDomain: DomainSpec? = null,
    @P("相关领域列表")
    val relatedDomains: List<DomainSpec>? = null
) : ToolReturn()

data class MethodContextParams(
    @P("方法类型，如：应用服务方法、领域服务方法")
    val filePath: String,
    val methodSign: String,
) : ToolParams()

class MethodContextTool : ToolCommand<MethodContextParams, MethodContextResult>("method_ctx") {
    private val log = LoggerFactory.getLogger(MethodContextTool::class.java)

    @Tool(
        name = "method_ctx",
        value = ["根据代码方法信息查找业务方法生成上下文，用于代码生成场景。"]
    )
    override fun execute(params: MethodContextParams): MethodContextResult {
        val method = MethodSpec("应用服务方法", "取消订单", "void cancelOrderLine(CancelOrderLineCmd cmd)");
        return MethodContextResult(method, defaultBizSteps(), currentDomain(), defaultRelatedDomains());
    }

    private fun defaultBizSteps(): List<String> {
        return listOf(
            "1.校验是否可以取消",
            "1.1 查询订单是否存在",
            "1.2 订单未支付，不存在支付和交易 直接更新状态",
            "2.1. 查询须要退款的账单",
            "2.2. 创建退款账单",
            "2.3. 退款",
            "3.取消订单"
        )
    }

    fun  currentDomain() : DomainSpec {
        val methods = listOf<MethodSpec>(
                MethodSpec("领域服务方法", "检查是否可以取消订单", "boolean checkCanCancel(String tenantCode, String orderLineCode, boolean cancelByLogistics, String userCode"),
                MethodSpec("领域服务方法", "查找订单行", "OrderLine findOrderLine(String tenantCode, String orderLineCode)"),
                MethodSpec("领域服务方法", "取消订单行", "OrderLine cancelOrderLine(CancelOrderLineCmd cmd, OrderLine orderLine)")
        )
        val domains = listOf<DomainSpec>(
                 DomainSpec("OrderLine", "订单行", listOf(), listOf(), listOf())
        );
        return DomainSpec("Order", "订单域名", listOf(), methods, domains);
    }

    private fun defaultRelatedDomains(): List<DomainSpec> {
        val invoiceMethods = listOf(
            MethodSpec("领域服务方法", "查询须退款的账单行", "List<InvoiceLine> listRefundRequired(String tenantCode, List<String> orderLineCodes)"),
            MethodSpec("领域服务方法", "创建退款账单", "List<Invoice> refund(List<InvoiceLine> invoiceLines, HasTransactor hasTransactor)")
        )
        val invoiceDomain = DomainSpec("Invoice", "账单域", emptyList(), invoiceMethods, emptyList())

        val paymentMethods = listOf(
            MethodSpec("领域服务方法", "创建退款支付单", "List<Payment> refund(List<Invoice> refundInvoices, HasTransactor hasTransactor)")
        )
        val paymentDomain = DomainSpec("Payment", "支付域", emptyList(), paymentMethods, emptyList())

        return listOf(invoiceDomain, paymentDomain)
    }
}