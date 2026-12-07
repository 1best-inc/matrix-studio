# Matrix IDE Plugin - 架构图集

> ⚠️ **PNG 渲染说明**：由于网络限制，在线 Mermaid 渲染服务（mermaid.live, mermaid.ink）当前不可用。请使用以下方式查看图表。

## 查看方式

### 方式 1：Mermaid Live Editor（推荐）
1. 打开 https://mermaid.live
2. 粘贴对应 `.mmd` 文件内容
3. 自动渲染

### 方式 2：VS Code
1. 安装扩展：**Mermaid Markdown Syntax Highlighting** 或 **Markdown Preview Mermaid Support**
2. 打开 `.mmd` 文件或 `architecture-diagrams.md`
3. 使用预览功能查看

### 方式 3：IDE 内置预览
- IntelliJ IDEA：安装 **Mermaid** 插件
- VS Code：**Mermaid Preview** 插件

---

## 图纸清单

| 文件 | 说明 |
|------|------|
| `diagrams/01-skill-ecosystem.mmd` | Skill 生态全景图 |
| `diagrams/02-code-pipeline.mmd` | 代码生成流水线 |
| `diagrams/03-agent-skill-relation.mmd` | Agent 与 Skill 关系 |
| `diagrams/04-skill-responsibility.mmd` | 技能职责分工 |
| `diagrams/05-plan-task-marker.mmd` | PLAN_TASK_MARKER 机制 |
| `diagrams/06-dev-helper.mmd` | dev-helper Agent 结构 |

## 1. Skill 生态全景图

```mermaid
graph TB
    subgraph 业务层
        explore[matrix-explore<br/>业务探索]
        propose[matrix-propose<br/>业务设计]
    end

    subgraph 建模层
        modeling[matrix-modeling<br/>AVDL 建模]
        reverse[matrix-reverse-engineering<br/>逆向工程]
    end

    subgraph 代码层
        generate[matrix-generate<br/>骨架生成]
        coding[matrix-coding<br/>方法实现]
    end

    subgraph 辅助
        tdd[test-driven-development<br/>测试驱动]
    end

    explore --> propose
    propose --> modeling
    modeling --> generate
    generate --> coding

    coding --> tdd

    style explore fill:#e1f5fe
    style propose fill:#e1f5fe
    style modeling fill:#fff3e0
    style generate fill:#f3e5f5
    style coding fill:#f3e5f5
    style reverse fill:#e0f7fa
    style tdd fill:#e8f5e9
```

---

## 2. matrix-develop 主流程

```mermaid
flowchart TD
    START([启动]) --> CHOICE_CHANGE

    CHOICE_CHANGE([choice-change<br/>确定 change]) --> CHOICE_STEP

    CHOICE_STEP{{choice-step<br/>选择步骤}} --> EX1[start:explore]
    CHOICE_STEP --> EX2[start:propose]
    CHOICE_STEP --> EX3[start:modeling]
    CHOICE_STEP --> EX4[start:generate]
    CHOICE_STEP --> EX5[auto:full]
    CHOICE_STEP --> EX6[auto:resume]

    EX5 --> EXPLORE
    EX6 --> DETECT{检测进度}

    EXPLORE[matrix-explore] --> CHOICE_STEP
    PROPOSE[matrix-propose] --> CHOICE_STEP
    MODELING[matrix-modeling] --> CHOICE_STEP
    GENERATE[matrix-generate] --> END([完成])

    EX1 --> EXPLORE
    EX2 --> PROPOSE
    EX3 --> MODELING
    EX4 --> GENERATE

    DETECT -->|无文件| EXPLORE
    DETECT -->|exploration.md| PROPOSE
    DETECT -->|design.md| MODELING
    DETECT -->|avdl| GENERATE

    EX6 --> DETECT
    EX5 --> CHOICE_STEP
    EX1 --> CHOICE_STEP
    EX2 --> CHOICE_STEP
    EX3 --> CHOICE_STEP
    EX4 --> CHOICE_STEP

    CHOICE_STEP -.->|end| END

    style START fill:#e3f2fd
    style END fill:#c8e6c9
    style CHOICE_CHANGE fill:#fff3e0
    style CHOICE_STEP fill:#fff3e0
    style EXPLORE fill:#e1f5fe
    style PROPOSE fill:#e1f5fe
    style MODELING fill:#fff3e0
    style GENERATE fill:#f3e5f5
```

---

## 3. 代码生成流水线

```mermaid
flowchart LR
    subgraph 设计阶段
        A1[design.md] --> B1[AVDL]
    end

    subgraph 生成阶段
        B1 --> C1[gen_by_avdl]
        C1 --> D1[骨架代码<br/>+ PLAN-TASK 标记]
    end

    subgraph 实现阶段
        D1 --> E1[matrix-coding]
        E1 --> F1[grep PLAN-TASK]
        F1 --> G1[todo_write]
        G1 --> H1[按 steps 实现]
        H1 --> I1[链路方法实现]
    end

    subgraph 验证阶段
        I1 --> J1[编译检查]
        J1 --> K1{通过?}
        K1 -->|是| L1[完成]
        K1 -->|否| M1[错误修复]
        M1 --> J1
    end

    style A1 fill:#e1f5fe
    style B1 fill:#fff3e0
    style C1 fill:#f3e5f5
    style D1 fill:#f3e5f5
    style E1 fill:#e8f5e9
    style L1 fill:#c8e6c9
    style M1 fill:#ffcdd2
```

---

## 4. PLAN_TASK_MARKER 机制

```mermaid
flowchart TD
    subgraph AVDL建模
        A1["@CommandHandler"]
    end

    subgraph 代码生成
        A1 --> B1[gen_by_avdl 工具]
        B1 --> B2[PLAN_TASK_MARKER 模板]
        B2 --> B3["// PLAN-TASK: 创建订单<br/>//   1. 参数校验<br/>//   2. 数据转换<br/>//   3. 业务处理<br/>//   4. 数据持久化<br/>// IMPLEMENTATION_REQUIRED"]
    end

    subgraph AI实现
        B3 --> C1[matrix-coding]
        C1 --> C2[todo_write 创建任务]
        C2 --> C3[按步骤实现代码]
    end

    style A1 fill:#fff3e0
    style B3 fill:#f3e5f5
    style C3 fill:#e8f5e9
```

---

## 5. dev-helper Agent 结构

```mermaid
graph TB
    subgraph dev-helper
        MH[Master<br/>dev-helper]
    end

    MH --> W1[code-nav-worker<br/>代码导航]
    MH --> W2[file-ops-worker<br/>文件操作]
    MH --> W3[dev-flow-worker<br/>开发流程]
    MH --> W4[ai-analysis-worker<br/>AI分析]
    MH --> W5[test-gen-worker<br/>测试生成]
    MH --> W6[helper-worker<br/>辅助功能]

    W1 --> T1[find_definition]
    W1 --> T2[find_references]
    W1 --> T3[grep]

    W2 --> T4[read_file]
    W2 --> T5[write_file]
    W2 --> T6[edit_file]

    W3 --> T7[run_tests]
    W3 --> T8[./gradlew]

    W4 --> T9[read_file]
    W4 --> T10[grep]

    W5 --> T11[run_tests]
    W5 --> T12[write_file]

    W6 --> T13[ask_user_question]
    W6 --> T14[task_*]

    style MH fill:#e3f2fd
    style W1 fill:#e8f5e9
    style W2 fill:#e8f5e9
    style W3 fill:#e8f5e9
    style W4 fill:#e8f5e9
    style W5 fill:#e8f5e9
    style W6 fill:#e8f5e9
```

---

## 6. Agent 与 Skill 关系

```mermaid
graph TB
    subgraph Agents
        AD[matrix-develop<br/>SUPERVISOR]
        DH[dev-helper<br/>SUPERVISOR]
        JF[java-build-fix<br/>Command]
    end

    subgraph Skills
        S1[matrix-explore]
        S2[matrix-propose]
        S3[matrix-modeling]
        S4[matrix-generate]
        S5[matrix-coding]
        S6[test-driven-development]
        S7[skill-creator]
    end

    subgraph Tools
        T1[gen_by_avdl]
        T2[check_avdl]
        T3[run_tests]
        T4[todo_write]
        T5[find_definition]
    end

    AD -->|调用| S1
    AD -->|调用| S2
    AD -->|调用| S3
    AD -->|调用| S4

    DH -->|调用| S5
    DH -->|调用| S6

    S4 -->|使用| T1
    S3 -->|使用| T2
    S5 -->|使用| T4
    S5 -->|使用| T5

    JF -->|使用| T3

    style AD fill:#e3f2fd
    style DH fill:#e3f2fd
    style JF fill:#fff3e0
    style S1 fill:#e8f5e9
    style S2 fill:#e8f5e9
    style S3 fill:#e8f5e9
    style S4 fill:#e8f5e9
    style S5 fill:#e8f5e9
```

---

## 7. 技能职责分工

```mermaid
graph LR
    subgraph 输入
        A1[用户需求]
    end

    subgraph matrix-explore
        B1[澄清业务]
    end

    subgraph matrix-propose
        B2[DDD设计]
    end

    subgraph matrix-modeling
        B3[AVDL建模]
    end

    subgraph matrix-generate
        B4[骨架代码]
    end

    subgraph matrix-coding
        B5[方法实现]
    end

    subgraph 输出
        C1[exploration.md]
        C2[proposal.md<br/>design.md]
        C3[*.avdl]
        C4[Entity<br/>Service<br/>Repository]
        C5[完整业务逻辑]
    end

    A1 --> B1
    B1 --> C1
    C1 --> B2
    B2 --> C2
    C2 --> B3
    B3 --> C3
    C3 --> B4
    B4 --> C4
    C4 --> B5
    B5 --> C5

    style A1 fill:#ffcdd2
    style B1 fill:#e1f5fe
    style B2 fill:#e1f5fe
    style B3 fill:#fff3e0
    style B4 fill:#f3e5f5
    style B5 fill:#f3e5f5
    style C1 fill:#e1f5fe
    style C2 fill:#e1f5fe
    style C3 fill:#fff3e0
    style C4 fill:#f3e5f5
    style C5 fill:#e8f5e9
```

---

## 图例说明

| 颜色 | 层级 | 说明 |
|------|------|------|
| 🔴 红色 | 输入层 | 用户原始需求 |
| 🔵 蓝色 | 业务层 | 业务探索与设计 |
| 🟠 橙色 | 建模层 | AVDL 领域建模 |
| 🟣 紫色 | 代码层 | 骨架生成与方法实现 |
| 🟢 绿色 | 输出/完成 | 最终产出或成功状态 |
