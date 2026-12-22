# Matrix Studio

> IntelliJ 平台的 DDD 低代码建模插件 —— 用 ASN（Matrix Schema Notation）描述领域模型，生成符合 DDD/CQS 分层的工程代码。

> 开源地址：<https://github.com/1best-inc/matrix-studio> ｜ Gitee 镜像：<https://gitee.com/ibest-inc/matrix-studio>

![License](https://img.shields.io/badge/License-MIT-green)
![Platform](https://img.shields.io/badge/IntelliJ%20IDEA-2025.3+-blue)
![JDK](https://img.shields.io/badge/JDK-21-orange)

## 项目状态：归档开源（Archived）

本项目原计划作为 **Matrix 生态**的低代码建模 IDE 插件（Matrix Studio），后来 AI 编码助手兴起，作者判断「IDE 内低代码生成」这条路的价值正在被 LLM 重构，于是停止更新。

现在将代码原样开源，**不再维护**，欢迎探讨：

- ASN 元模型与 ANTLR DSL 的设计（`matrix-asn` / `antlr`）
- 如何用 DDD 分层去组织一个 IntelliJ 插件本身（`plugin-domain` / `plugin-infra`）
- 低代码生成与 LLM 辅助生成的融合方案（`matrix-gen` / `matrix-llm`）

如果你在做一个类似的建模插件或 DSL 工具，希望这些代码能给你一些参考。

项目归档后，团队把精力放在了同一套 DDD 理念的产品化上：私有化 DevOps 平台 [**脉冲 TechOps（Pulse）**](https://www.1best-inc.com/product/pulse/)。

## 它能做什么

- **IDL 编辑**：`.avdl`（Avro IDL 扩展）语法的编辑支持，基于 ANTLR 定义 `Mdl` / `Idl` 语法
- **ASN 语义模型**：限界上下文（Bounded Context）、原型（Archetype）、前端抽象（Page / Component / Route）等元模型
- **代码生成**：从设计资产（IDL）生成符合 DDD 分层的 Java 工程，生成的代码是标准 Java，不依赖黑盒 Runtime
- **AI 辅助**：内置 LLM 接入层（langchain4j），提供 Agent / Skill 机制的建模辅助

## 模块结构

| 模块 | 说明 |
| :--- | :--- |
| `matrix-annotation` | 生成代码所依赖的注解 |
| `matrix-asn` | ASN 元模型（限界上下文、原型、前端抽象等） |
| `matrix-idl` | IDL 解析与 PSI 支持（ANTLR） |
| `matrix-gen` | 代码生成引擎（CodeAccess / CodeEditor / Generator / TemplateEngine 扩展点） |
| `matrix-llm` | LLM 接入层：AgenticManager、DeepAgent、Tool/Skill 机制 |
| `plugin-domain` | 插件本体的领域层（DDD 分层示范） |
| `plugin-infra` | 插件本体的基础设施层 |
| `src`（根模块） | 插件宿主与 UI（IntelliJ Platform + Jewel Compose） |

## 构建

需要 JDK 21。

```bash
# 本地运行插件的沙箱 IDE
./gradlew runIde

# 构建
./gradlew build
```

## 相关项目

- **Matrix Framework**：配套的后端 DDD/CQS 轻量框架，介绍与文档见 [一佳技术官网](https://www.1best-inc.com/)。
- **脉冲 TechOps（Pulse）**：同一套 DDD/CQS 理念落地的私有化 DevOps 平台——把「需求 → 版本 → 应用 → 部署 → 测试 → 发布 → 验证」串成一条链路，外加中间件申请/审批/自动搭建与 DORA 度量；一条命令即可自举装到自己的服务器，数据不出自己的域。
  - 产品介绍：<https://www.1best-inc.com/product/pulse/>
  - 申请试用（90 天试用 License）：<https://www.1best-inc.com/>

## 第三方代码声明

- `src/main/kotlin/ru/dsudomoin/claudecodegui/` 目录的 UI 骨架来自 GitHub 用户 **dsudomoin** 的开源项目 **claude-code-gui**（IntelliJ 平台的 Claude Code 图形界面插件），本项目在其基础上做了适配改造。原仓库现已不可访问，如有版权疑问请提 Issue 联系。
- 该目录中的 OAuth `CLIENT_ID` 为 Claude 的公开常量，非私密凭据。

## License

[MIT](./LICENSE)
