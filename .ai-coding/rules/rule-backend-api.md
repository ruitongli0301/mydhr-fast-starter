---
id: RULE-BACKEND-API
name: 后端四层架构与 API 开发规范
category: backend / api
update: 2026-08-30
tags: [Controller, Service, Mapper, VO, BO, AutoMapper, Mapstruct, 四层架构, 权限注解, SaToken, 分页, 事务, ILlmInvoker, OkHttpUtil]
---

# 规范名称: 后端四层架构与 API 开发规范

## 1. 业务模块包结构与跨模块依赖铁律

### A. 模块包结构
每个业务模块统一位于 `org.mydhr.{module}` 下：
```
org.mydhr.{module}/
├── controller/                 # 控制器层 ({Entity}Controller.java)
├── service/                    # 服务层 (I{Entity}Service.java & impl/{Entity}ServiceImpl.java)
├── mapper/                     # 数据访问层 ({Entity}Mapper.java & XML)
└── domain/                     # 领域模型
    ├── {Entity}.java           # 数据库实体 (继承 TenantEntity)
    ├── vo/{Entity}Vo.java      # 视图对象 (返回前端)
    └── bo/{Entity}Bo.java      # 业务对象 (接收前端入参)
```

### B. 跨模块调用铁律
- ❌ **严禁**：直接 `import` 另一个业务模块的实现类（如 `mydhr-recruitment` 直接引入 `mydhr-system` 的 ServiceImpl）。
- ✅ **推荐**：所有跨模块调用必须通过 `mydhr-modules-api` 下的 API 接口（如 `mydhr-system-api`、`mydhr-chat-api`）。
- ✅ **公共代码**：通用基类与工具类放于 `mydhr-common-*` 模块中。

---

## 2. 领域模型 (Domain) 编写规范

### A. 实体类 (Entity)
```java
package org.mydhr.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mydhr.common.tenant.core.TenantEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_demo_item")
public class SysDemoItem extends TenantEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private String itemName;
    private String itemCode;
    private String status;
}
```

### B. 视图对象 (VO) —— ⚠️ 致命暗坑规避
> [!IMPORTANT]
> 项目使用 `mapstruct-plus` 进行 Entity $\rightarrow$ Vo 编译期自动转换。**VO 类必须添加 `@AutoMapper(target = {Entity}.class)`**，缺少此注解会导致运行时报 `cannot find converter from Xxx to XxxVo` 500 异常。
> 
> **复杂/非对称字段映射铁律（彻底根治 MapStruct 编译期 `Can't map property` 报错）**：
> 1. **严禁同名异构**：当 VO 属性与 Entity 内部 JSON/集合字段泛型不一致（如 Entity 为 `List<Map<String, Object>>`，VO 为 `List<ChildVo>`）时，**严禁在 VO 中声明相同的属性名**！因为 MapStruct-Plus 的逆向映射器 (`EntityToVoMapper`) 会按属性名强行反射推导，且无法被 VO 上的 `@AutoMapping` 反向忽略。
> 2. **唯一正确解法（物理名称解耦 + Jackson 映射）**：
>    在 VO 中将属性重命名（如 `detailItems` 或 `approvalSteps`），并标注 `@JsonProperty("detailList")`。这样 MapStruct 因属性名不同自动跳过，而前端收到的 JSON 键名依然 100% 保持契约一致！
> 3. **严禁手写同名 getter/setter 方法**：
>    MapStruct 依据 JavaBean 规范扫描 public getter/setter。即便属性名已重命名，若类中保留了 `getDetailList()` / `setDetailList()`，MapStruct 仍会反射出虚拟同名属性 `detailList` 导致逆向推导报错！必须完全依赖 Lombok 配合 `@JsonProperty`，杜绝手动覆写。

```java
package org.mydhr.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.mydhr.system.domain.SysDemoItem;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@AutoMapper(target = SysDemoItem.class) // 👈 必须加此注解！
public class SysDemoItemVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String itemName;
    private String itemCode;
    private String status;
    private Date createTime;

    /**
     * 与 Entity 内部 Map 结构泛型不一致的复杂字段：
     * 1. 属性名命名为 detailItems（与 Entity 的 detailList 不同名，彻底断绝 MapStruct 同名类型推导）
     * 2. 通过 @JsonProperty("detailList") 保证前端 JSON 键名不变
     * 3. 在 ServiceImpl 中通过 vo.setDetailItems(...) 手工转换
     */
    @JsonProperty("detailList")
    private List<ChildItemVo> detailItems;
}
```

### C. 业务入参对象 (BO) 与日期反序列化铁律
入参 BO 接收前端 `@RequestBody` JSON 数据：
1. **继承基类**：必须继承 `BaseEntity`；
2. **校验分组**：新增使用 `AddGroup.class`，编辑使用 `EditGroup.class`；
3. **日期格式化与时区失真铁律（强制 timezone = "GMT+8"）**：
   - 所有 `Date`、`LocalDate`、`LocalDateTime` 类型的入参 BO 与出参 VO 属性，**必须显式成对声明 `@JsonFormat(..., timezone = "GMT+8")` 与 `@DateTimeFormat`**：
     ```java
     /** 设立日期（年月日） */
     @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
     @DateTimeFormat(pattern = "yyyy-MM-dd")
     private Date setupDate;

     /** 生效时间（年月日时分秒） */
     @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
     @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
     private Date effectiveTime;
     ```
   - ⚠️ **时区少一天灾难根因**：Jackson 的 `@JsonFormat` 默认采用 `UTC` (GMT+0) 时区反序列化。当前端传入 `"2018-10-17"`（无时分秒），Jackson 按 UTC 解析为 `2018-10-17 00:00:00 UTC`。而在国内系统（GMT+8）或者写入数据库按本地时间时，或者从数据库读出转 UTC 格式化时，会产生 8 小时的时差倒退，直接变成前一天的 `2018-10-16 16:00:00`，格式化出来即显示为 **"2018-10-16"（少一天）**！
   - **铁律**：所有 `@JsonFormat` 必须显式声明 `timezone = "GMT+8"`，严禁裸写 `@JsonFormat(pattern = "yyyy-MM-dd")`！
   - 严禁在 BO 中裸写 `private Date xxxDate;`，否则当前端传入字符串时，Jackson 默认校验抛出 400 反序列化崩溃！
4. **禁止暴露只读元数据**：BO 中严禁定义或接收 `createTime`, `updateTime`, `children` 等只读/计算字段。
5. **AutoMapper 实体映射铁律（强制）**：
   - 凡存在对应持久化实体 `{Entity}.java` 的主业务 BO，类头部**必须显式标注 `@AutoMapper(target = {Entity}.class)`**！
   - 底层 ServiceImpl（如 `insertByBo`、`updateByBo`）使用 `MapstructUtils.convert(bo, {Entity}.class)` 转换为持久化对象，强依赖 MapStruct 编译期基于 `@AutoMapper` 生成对应的 Mapper 实现类。若缺少此注解，运行时将直接抛出 `cannot find converter from {Entity}Bo to {Entity}` 500 崩溃！

---

## 3. 事务处理与副作用后置规范 (Transaction Guidelines)

### A. 事务注解声明
- 所有涉及写操作的 Service 方法必须显式声明：
  ```java
  @Transactional(rollbackFor = Exception.class)
  ```
  禁止裸写 `@Transactional`（默认不捕获受检异常）。

### B. 严禁在事务内执行耗时 RPC / 大模型 LLM 调用
- ❌ **长事务反模式**：
  ```java
  @Transactional(rollbackFor = Exception.class)
  public void processDoc(Long docId) {
      // 错误：在 DB 事务内调用耗时 10s+ 的大模型，导致数据库连接池耗尽！
      String summary = llmInvoker.chatSync("...");
      docMapper.updateSummary(docId, summary);
  }
  ```
- ✅ **正确模式**：先调用外部 LLM / OCR 获取结果，再开启小事务写库。

### C. 事务后置清理与 MQ 广播 (afterCommit)
- 凡是需要在事务提交后淘汰 Redis 缓存、发送 MQ 消息、或推送 SSE/WebSocket 的逻辑，必须使用 `TransactionHelper.afterCommit`：
  ```java
  @Transactional(rollbackFor = Exception.class)
  public void updateUser(UserBo bo) {
      baseMapper.updateById(entity);
      // 事务提交后安全失效缓存，杜绝数据未提交缓存先被删导致并发读旧数据回填
      TransactionHelper.afterCommit(() -> {
          RedisUtils.deleteObject("sys_user:" + bo.getUserId());
          rabbitTemplate.convertAndSend("user.exchange", "user.update", bo.getUserId());
      });
  }
  ```

---

## 4. 全局会话与公共底座调用规范

### A. 统一会话参数 (`LoginHelper`)
- 必须通过 `LoginHelper` 获取当前用户与租户信息，禁止从 `HttpServletRequest` 手动提取：
  ```java
  Long userId = LoginHelper.getUserId();
  String tenantId = LoginHelper.getTenantId();
  LoginUser user = LoginHelper.getLoginUser();
  ```

### B. 大模型调用 (`ILlmInvoker`)
- 统一通过 `ILlmInvoker` 进行 LLM 同步与流式调用：
  ```java
  @Autowired
  private ILlmInvoker llmInvoker;

  // 极简调用
  String result = llmInvoker.chatSync("提取文本");
  // 结构化调用
  LlmResponse response = llmInvoker.execute(LlmRequest.builder()
      .prompt(prompt)
      .modelCategory("chat")
      .enableThinking(false)
      .build());
  ```

### C. 外部 HTTP 调用 (`OkHttpUtil`)
- 统一通过 `OkHttpUtil` 发起外部请求，禁止业务模块随意 new 客户端：
  ```java
  String respJson = OkHttpUtil.doPostJson("https://api.external.com/pay", headers, jsonBody);
  ```

---

## 5. 后端字段级安全双端纵深防护规范 (DoD-Sec-1)

为彻底阻断“前端卡片虽隐藏但抓包仍可窃密”、“绕过前端表单校验直接 POST/PUT 越权篡改只读敏感字段”的漏洞，后端统一建立双端纵深安全防护体系：

### A. 查询端防护机制 (`FieldPermissionResponseBodyAdvice`)
- **运行原理**：
  - 由 `mydhr-common-web` 提供全局 `FieldPermissionResponseBodyAdvice`；
  - 在 Controller 返回数据后、Jackson 序列化输出 JSON 前，切面拦截 `R<T>`、`TableDataInfo<T>`、`List<T>` 或业务 VO 对象；
  - 依据 `@AutoMapper`、`@TableName` 或 `@FieldEntity` 自动推导实体编码 `entityCode`，从 Redis/权限服务读取当前登录用户角色对该实体的字段权限映射表；
  - **对无权查看（`ispower === 0`）的字段属性值自动置为 `null`**；
  - 超级管理员（`LoginHelper.isSuperAdmin()`）自动全局豁免；
- **业务开发契约**：
  - **严禁**在具体业务 Service 中手写冗余的 `vo.setSalary(null)`、`vo.setIdCard(null)` 脱敏代码，统一交由底座全局拦截器自动处理！
  - 新建 VO 类时，只要标准声明 `@AutoMapper(target = Entity.class)`（或标注 `@FieldEntity("entity_code")`），无需任何额外配置即可自动获得全量脱敏保护。

### B. 提交端防护机制 (`FieldPermissionTamperAspect`)
- **运行原理**：
  - 由 `mydhr-common-web` 提供基于 Spring AOP 的防越权篡改切面；
  - 自动拦截所有 `@PutMapping`、通用保存接口（`CommonSaveController.save`）及显式标注 `@CheckFieldPermission` 的更新方法；
  - 切面获取当前用户对该实体的字段权限，锁定所有标记为**只读（`ispower === 1`）**或**受限（`ispower === 0`）**的敏感字段；
  - 比对更新请求载荷中的新值 vs 数据库历史持久化旧值：
    - **若检测到只读字段被篡改**：
      - 默认策略 `EXCEPTION`：立即抛出 `ServiceException("安全校验失败：当前角色无权修改只读或受限字段 [xxx]！")`，直接阻断恶意提交；
      - 可选策略 `RESTORE_OLD`：将该字段自动还原为数据库历史旧值，允许其余合法字段正常入库。
- **业务开发契约**：
  - 针对非通用保存的专用 Controller 更新接口，若方法非 `@PutMapping` 映射（如特殊的 `@PostMapping("/update")`），必须在方法或类上显式声明：
    ```java
    @CheckFieldPermission(entity = "party_member")
    @PostMapping("/customUpdate")
    public R<Void> customUpdate(@RequestBody PartyMemberBo bo) { ... }
    ```

---

## 6. 持久层原生 SQL、多租户隔离与大图谱 OOM 防护铁律 (DoD-Sec-2)

在处理通用主数据查询、动态物理表读取或大图谱拓扑构建时，必须建立严密的工业级安全与性能防线：

### A. 多租户数据隔离防线 (Tenant Isolation Guardrail)
- **核心漏洞场景**：直接注入 `JdbcTemplate` 执行原生 SQL（如 `SELECT * FROM tableName`），会绕过 MyBatis-Plus 的自动多租户插件。若未手工追加租户条件，将造成跨租户数据越权与严重泄漏！
- **刚性铁律**：
  * 凡直接使用 `JdbcTemplate` 或原生 SQL 查询业务表，**必须显式在 WHERE 条件中注入当前登录租户 ID 过滤**（如 `WHERE tenant_id = ?`），入参绑定 `LoginHelper.getTenantId()`；
  * 严禁无租户条件直接 `SELECT *` 或 `COUNT(*)`。

### B. 动态 SQL 注入与软删除过滤刚性禁令
- **列名注入漏洞防御**：
  * 动态更新物理表（如 Smart Grid 批量保存）时，**更新的列名必须严格通过静态白名单校验**；
  * 严禁直接将前端传入的 JSON Map Key 拼接入 `UPDATE tableName SET \`${colKey}\` = ?`！若 Key 未在实体或白名单列配置中定义，直接抛出 `ServiceException("非法列名更新请求")`；
- **软删除数据过滤**：
  * 原生 SQL 必须统一过滤软删除标识：`del_flag = '0'` 或 `is_del = 0`，杜绝已被删除的历史脏数据回显。

### C. 大图谱与大数据量接口防 OOM 阈值保护 (Anti-OOM Protection)
- **核心故障场景**：在构建主数据全景图谱、组织汇报树或因果拓扑时，无视数据量全表 `SELECT *` 并加载至 JVM 内存进行两层 `for` 循环遍历，导致生产环境堆内存被打满触发 OOM 宕机；
- **保护规范**：
  * 图谱接口必须声明明确的最大节点采样阈值（如单类实体 `LIMIT 50` 或全图上限 `200` 个核心节点）；
  * 对超大体量节点（如数十万员工），必须支持按领域（Domain）、业务单元（BU）或目标概念（Target Concept）进行定向剪枝子图查询，严禁无限制全量捞取。

### D. VO 强制接入 `@AutoMapper` 统一转换引擎
- **严禁手写样板代码**：实体与 VO 之间转换必须完全交由 `mapstruct-plus` 处理，在 VO 类上标注 `@AutoMapper(target = Entity.class)`；
- **禁令**：严禁在 ServiceImpl 中手写冗长庞大的 `convertToVo(Entity entity)`（手写数十个 `set` 极易漏字段且维护成本极高）；复杂字段按规范第 2 节使用重命名 + `@JsonProperty` 解耦。

### E. 长事务与慢 I/O 隔离规范
- **禁止事务内慢操作**：类上声明 `@Transactional(rollbackFor = Exception.class)` 时，严禁在事务方法内部执行循环外部接口调用、批量本体网络同步或大批量复杂运算；
- **正确做法**：将长耗时同步操作拆分出独立方法或异步任务（`@Async`），避免长事务排它锁拖垮数据库连接池。


