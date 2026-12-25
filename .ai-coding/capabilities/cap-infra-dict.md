---
id: CAP-INFRA-DICT
name: 系统数据字典与级联翻译底座
category: backend / frontend / infra
update: 2026-08-28
tags: [字典, 数据字典, dict, /system/dict/batch, 级联下拉, DictCacheUtils, ISysDictTypeService]
---

# 能力名称: 系统数据字典与级联翻译底座 (Sys Dict Engine)

## 1. 核心定位与适用场景
- **解决什么问题**：全系统静态字典、动态 SQL/CAS 级联字典的统一获取、参数化查询、Redis 缓存预热与高效翻译。
- **何时使用**：
  - 前端页面初始化需要加载下拉字典（单拉或批量拉取）。
  - 后端业务代码需要进行 Dict Value $\leftrightarrow$ Label 双向翻译。
  - 动态级联下拉（如省市区、按租户查组织树）。

## 2. 核心调用契约 (Contract)

### A. 前端 HTTP 调用接口
- **单字典查询（支持带参）**：`GET /system/dict/data/type/{dictType}?parentId=110000`
- **批量获取字典 Map（推荐）**：`POST /system/dict/batch/map`
  ```json
  {
    "sys_user_sex": {},
    "city_list": { "parentId": "110000" }
  }
  ```
- **实体绑定字典全量获取**：`POST /system/dict/entity/{entityCode}`

### B. 后端 Java 工具与服务接口
- **服务注入**：`org.mydhr.system.service.ISysDictTypeService`
- **核心翻译与查询方法**：
  ```java
  // 1. 获取字典列表（支持传参）
  List<SysDictDataVo> selectDictDataByType(String dictType, Map<String, Object> params);
  
  // 2. 翻译 Label（支持显式入参，或隐式自动提取 Spring 请求上下文）
  String getDictLabel(String dictType, String dictValue, String separator, Map<String, Object> params);
  ```
- **缓存清理工具**：`DictCacheUtils.clearDictCache(String dictType)`

## 3. 反模式替代指引 (Anti-Patterns)
- ❌ **禁止**：业务模块自己写 SQL 查询 `sys_dict_data` 表或自己维护内存字典 Map。
- ❌ **禁止**：在循环中每次调用 HTTP 请求查询单个字典，必须使用 `POST /system/dict/batch/map` 批量获取。
- ❌ **禁止**：带参动态字典（包含 `[s:]`/`[p:]`）强行写 Redis 缓存，带参字典由框架自动路由实时查库。
- ❌ **严禁**：在业务 Controller 里私开平铺的 `GET /queryList` 供前端下拉使用！实体轻量下拉数据源（如组织、部门、员工简表）必须统一作为 SQL 动态字典配置到 `sys_dict_type`。
- ❌ **严禁**：前端在抽屉或表单组件内手写 `loadOrgs()` 等异步网络请求！必须通过 `useFormPageInit({ config: { dictionaries: ['party_org_select'] } })` 统一拉取。

## 4. 黄金最小代码示例 (Minimal Skeleton)

### A. SQL 动态字典声明规范 (sys_dict_type DDL):
```sql
-- 必须固定别名：dictValue (主键/值), dictLabel (显示名称), 可选 dictParentValue (树形父级)
INSERT INTO `sys_dict_type` (
    `dict_name`, `dict_type`, `dict_category`, `dict_sql`, `status`, `if_system`, `del_flag`
) VALUES (
    '党组织下拉字典',
    'party_org_select',
    'sql', -- 字典分类为 sql
    'SELECT id AS dictValue, org_name AS dictLabel FROM party_org WHERE del_flag = \'0\' ORDER BY id ASC',
    '0', '1', '0'
);
```

### B. 后端 Java 字典翻译示例：
```java
@Service
@RequiredArgsConstructor
public class DemoServiceImpl implements IDemoService {

    private final ISysDictTypeService sysDictTypeService;

    public void processData(DemoVo vo) {
        // 翻译员工状态 (无参静态字典)
        String statusLabel = sysDictTypeService.getDictLabel("sys_user_status", vo.getStatus());
        vo.setStatusLabel(statusLabel);
    }
}
```

### C. 前端无感消费示例 (useFormPageInit / useListPageInit):
```typescript
// 1. 在 Hook 配置中直接声明字典类型编码
const { config } = useFormPageInit({
  config: {
    dictionaries: ['party_org_select'],
  },
})

// 2. 模板中直接消费，底层自动批量拉取并处理 { title, value } 映射
<AppSelect
  v-model="formData.orgId"
  label="所属党组织"
  :items="getDictItems(config, 'party_org_select')"
  item-title="title"
  item-value="value"
/>
```
