# Gateway Client Impl 实现指南

## 职责

实现 GatewayClient 接口，调用 RPC Wrapper 完成外部服务交互：
- 实现 GatewayClient 接口方法
- Domain 模型 ↔ 外部模型转换
- 调用 RPC Wrapper 完成实际调用

## 位置

```
src/main/java/xxx/infrastructure/gatewayimpl/client/
```

## 标准模板

```java
@Component
@RequiredArgsConstructor
public class FreightClientImpl implements FreightClient {
    
    private final FreightRpcWrapper rpcWrapper;
    private final FreightConvertor convertor;
    
    @Override
    public FreightResult getFreight(FreightRequest request) {
        // Domain 模型 → 外部模型
        ExternalFreightRequest external = convertor.toExternal(request);
        
        // 调用 RPC Wrapper
        ExternalFreightResult externalResult = rpcWrapper.getFreight(external);
        
        // 外部模型 → Domain 模型
        return convertor.toDomain(externalResult);
    }
}
```

## 设计原则

1. **实现接口**：必须实现对应的 GatewayClient 接口
2. **模型转换**：负责 Domain 模型与外部模型的双向转换
3. **调用 Wrapper**：通过 RPC Wrapper 完成实际外部调用

## 上下游关系

| 上游 | 下游 |
|------|------|
| DomainService | RPC Wrapper |

## 参考

- GatewayClient 接口：`components/gateway-client.md`
- RPC Wrapper：`components/rpc-wrapper.md`