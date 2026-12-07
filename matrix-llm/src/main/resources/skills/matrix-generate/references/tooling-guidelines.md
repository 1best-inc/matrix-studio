# 编码惯用法介绍

- 默认使用 JDK 原生与工程现有框架工具（java.time、java.util.Objects、Collections）
- 若工程已引入 Hutool：可优先使用 StrUtil、CollUtil、DateUtil 三类基础工具
- 类型转换优先使用 MapStruct（已引入时）：定义 Convertor 接口，@Mapper(componentModel = "spring")
- Convertor 放在 infrastructure 的 convertor 包；应用/领域层仅依赖接口，避免 BeanUtils.copyProperties
- 日志统一使用 slf4j，不使用 System.out/System.err

说明：本指南为可选参考，调用方可按需扩展与细化。
