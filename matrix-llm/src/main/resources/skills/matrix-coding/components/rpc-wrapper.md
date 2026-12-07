# RPC Wrapper 实现指南

## 职责

封装底层 RPC/HTTP 客户端调用：
- 封装 Feign/RestTemplate/gRPC 等底层调用
- 请求参数封装与响应解析
- 统一异常处理和重试

## 位置

```
src/main/java/xxx/infrastructure/wrapper/
```

## 标准模板

```java
@Component
@RequiredArgsConstructor
public class FreightRpcWrapper {
    
    private final FreightFeignClient feignClient;
    
    public ExternalFreightResult getFreight(ExternalFreightRequest request) {
        try {
            return feignClient.getFreight(request);
        } catch (FeignException e) {
            log.error("调用运费服务失败", e);
            throw new ExternalServiceException("运费服务调用失败", e);
        }
    }
}
```

## 设计原则

1. **只做通信**：只负责底层通信，不做业务逻辑
2. **统一异常**：将底层异常转换为统一的业务异常
3. **参数透传**：直接透传外部服务的数据模型

## 上下游关系

| 上游 | 下游 |
|------|------|
| GatewayClientImpl | 外部服务（HTTP、RPC、MQ 等） |

## 参考

- GatewayClientImpl 实现：`components/gateway-client-impl.md`