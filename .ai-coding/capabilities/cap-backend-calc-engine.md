---
id: CAP-BACKEND-CALC-ENGINE
name: 后端确定性规则与计算引擎底座 (BudgetCalcEngine 调用规范)
category: backend / calculation
update: 2026-09-15
tags: [计算引擎, Aviator, BudgetCalcEngine, DAGResolver, 四大守恒, 参数快照, 穿透反查, Lineage, 调用规范]
---

# 能力名称: 后端确定性规则与计算引擎底座 (BudgetCalcEngine 调用规范)

## 1. 核心定位与设计原则
- **底座已在 `mydhr-common-core` 完整就绪**：底座源码位于 `org.mydhr.common.core.calc.*`，开箱即用。
- **严禁重复开发**：任何预算模块（薪酬、编制、社保、分摊、守恒）开发时，**直接调用本引擎已封装的核心 API**，严禁在业务模块中重复写 Aviator 初始化、重复写拓扑排序算法或手写平账逻辑！
- **适用场景**：
  1. 单公式求值（支持 Aviator 表达式及内置 `clamp`, `ifnull` 自定义安全函数）；
  2. 多科目多节点 DAG 依赖解析与月度费用顺序调度；
  3. 单步计算轨迹日志（Lineage）自动组装，支持 2 次点击穿透反查；
  4. 四大守恒校验强断言（0.00 元差额容忍）与尾月平账调平（Penny Balancing）。

---

## 2. 依赖引入契约 (已全局就绪)

`mydhr-common-core` 已统一引入 Aviator 5.3.3 并封装完整能力。业务模块只需直接 import：
```java
import org.mydhr.common.core.calc.engine.BudgetCalcEngine;
import org.mydhr.common.core.calc.engine.DAGResolver;
import org.mydhr.common.core.calc.engine.FourWayBalancingAssertor;
import org.mydhr.common.core.calc.model.CalcNode;
import org.mydhr.common.core.calc.model.CalcTraceContext;
import org.mydhr.common.core.calc.exception.BudgetBalancingException;
import org.mydhr.common.core.calc.exception.CalculationCycleException;
```

---

## 3. 标准调用范式与黄金代码 (Invocation Guide)

### 🟢 场景 A：单公式快速求值 (Single Expression)
用于社保上下限封顶保底、调薪比例测算或工时折算：
```java
Map<String, Object> env = new HashMap<>();
env.put("baseSalary", new BigDecimal("40000.00"));
env.put("lowerLimit", new BigDecimal("6326.00"));
env.put("upperLimit", new BigDecimal("33891.00"));
env.put("rate", new BigDecimal("0.16"));

// clamp(val, min, max) 为底座注册的安全内置函数
// scale: 2 表示最终金额保留 2 位小数；若为中间费率请传 6
BigDecimal result = BudgetCalcEngine.executeSingle(
    "clamp(baseSalary, lowerLimit, upperLimit) * rate", env, 2
);
// 输出: 5422.56
```

---

### 🟢 场景 B：DAG 多科目联动计算与单步血缘追踪 (Full Pipeline with Lineage)
用于月度薪酬福利全套计算（基本工资 -> 社保 -> 公积金 -> 人工成本合计），并自动沉淀穿透追溯轨迹：
```java
// 1. 组装计算图节点 (声明依赖关系)
List<CalcNode> nodes = new ArrayList<>();
nodes.add(CalcNode.builder()
    .code("monthlyBase")
    .name("月度基本工资")
    .expression("annualSalary / 12 * fte")
    .dependencies(Collections.emptyList())
    .build());

nodes.add(CalcNode.builder()
    .code("pensionCompany")
    .name("养老保险(企业)")
    .expression("clamp(monthlyBase, 6326, 33891) * 0.16")
    .dependencies(List.of("monthlyBase")) // 依赖 monthlyBase
    .build());

nodes.add(CalcNode.builder()
    .code("totalCost")
    .name("人工成本合计")
    .expression("monthlyBase + pensionCompany")
    .dependencies(List.of("monthlyBase", "pensionCompany"))
    .finalOutput(true) // 最终输出节点自动舍入为 2 位小数
    .build());

// 2. 初始化入参快照与血缘跟踪上下文
Map<String, Object> initialEnv = new HashMap<>();
initialEnv.put("annualSalary", new BigDecimal("240000.00"));
initialEnv.put("fte", new BigDecimal("1.0"));

CalcTraceContext traceContext = CalcTraceContext.builder()
    .targetKey(employeeId)
    .period("2027-04")
    .snapshotId(snapshotId)
    .ruleVersion("V2027.1")
    .build();

// 3. 一键调用 DAG 引擎：内部自动拓扑排序、防死循环检查、顺序求值并写入单步轨迹
Map<String, BigDecimal> results = BudgetCalcEngine.executeDAG(nodes, initialEnv, traceContext);

// 4. 将 traceContext 直接序列化入库 (bg_calc_log 表)，即刻支撑前端穿透反查！
```

---

### 🟢 场景 C：四大守恒强校验与尾差平账 (Penny Balancing)
用于审批单元提交、数据归集或月度平摊：
```java
// 1. 12 个月平摊除不尽时的尾差平账调平 (如 10000 / 12 产生的 0.04 差额自动平入尾月)
List<BigDecimal> balancedMonthlyValues = FourWayBalancingAssertor.balancePennyDiff(rawMonthlyList, targetTotal);

// 2. 四重守恒强断言 (人员明细 vs 13大类科目汇总 vs 三大费用)
// 若差异 > 0.00 元，底层自动抛出 BudgetBalancingException 阻断流程并返回精确定位
FourWayBalancingAssertor.assertBalance("人员明细汇总 vs 13大类科目汇总", detailTotal, subjectTotal);
FourWayBalancingAssertor.assertBalance("13大类科目汇总 vs 三大费用归集", subjectTotal, threeCategoryTotal);
```

---

## 4. 架构禁令与红线 (Red Lines)
1. 🛑 **严禁在业务 Controller/Service 中自行 new AviatorEvaluatorInstance**：必须统一调用 `BudgetCalcEngine.executeSingle` 或 `executeDAG`，以保证单例编译缓存与自定义函数一致。
2. 🛑 **严禁使用浮点数 (float/double) 进行业务计算**：必须始终使用 `BigDecimal`。
3. 🛑 **严禁跳过守恒校验直接提交审批单元**：审批单元提交接口必须前置调用 `FourWayBalancingAssertor.assertBalance`。
4. 🛑 **严禁捕获并静默吞掉 `CalculationCycleException`**：成环异常是严重业务配置错误，必须向上抛出由全局异常处理器拦截并展示环路路径。
