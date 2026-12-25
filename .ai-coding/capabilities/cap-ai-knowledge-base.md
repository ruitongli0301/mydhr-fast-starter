---
id: CAP-AI-KNOWLEDGE-BASE
name: 垂直业务知识库扩展底座
category: backend / ai
update: 2026-08-28
tags: [知识库, 向量检索, IBaseKnowledgeService, smart-search, UnifiedKnowledgeController, RAG, 政策库, 法律法规]
---

# 能力名称: 垂直业务知识库扩展底座 (Vertical RAG Knowledge Engine)

## 1. 核心定位与适用场景
- **解决什么问题**：在系统统一知识库网关下，标准化、低代码接入新的垂直业务文档知识库（如：`company_policy` 公司政策、`legal_case` 法律案例、`law_regulation` 法律法规等），支持统一 NLU 意图识别、向量召回与精准问答。
- **何时使用**：业务新增专属文档知识库类型并需要集成到全局智能检索（`smart-search`）时。

## 2. 核心调用契约 (Contract)
- **统一网关入口**：`org.mydhr.knowledge.controller.UnifiedKnowledgeController`
- **动态服务路由器**：`org.mydhr.knowledge.service.router.KnowledgeRouter`
- **强制继承基类接口**：`org.mydhr.knowledge.service.IBaseKnowledgeService`

### 必须覆写的 4 个核心方法：
1. `String getBusinessType()`：返回唯一的业务标识（如 `"legal_case"`）。
2. `String getSchemaJson()`：返回该知识库的元数据过滤 Schema JSON（用于 NLU 意图识别）。
3. `List<VectorMatchVo> queryRaw(QueryVectorBo bo)`：底层向量多路召回核心。
4. `List<HitVo> query(QueryVectorBo bo)`：上层标准化结果组装。

## 3. 反模式替代指引 (Anti-Patterns)
- ❌ **禁止**：新建知识库接口不实现 `IBaseKnowledgeService`（会导致 `KnowledgeRouter` 无法注册，`smart-search` 抛出 404/500）。
- ❌ **禁止**：业务层私自连接向量数据库（Chroma/Milvus），必须统一调用底层 `vectorStoreService`。

## 4. 黄金最小代码示例 (Minimal Skeleton)

```java
package org.mydhr.knowledge.service.impl;

import org.mydhr.knowledge.service.IBaseKnowledgeService;
import org.mydhr.knowledge.domain.bo.QueryVectorBo;
import org.mydhr.knowledge.domain.vo.VectorMatchVo;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LegalCaseKnowledgeServiceImpl implements IBaseKnowledgeService {

    @Override
    public String getBusinessType() {
        return "legal_case"; // 必须与数据库配置的 businessType 一致
    }

    @Override
    public String getSchemaJson() {
        return LegalCaseMetadataSchema.SCHEMA_JSON;
    }

    @Override
    public List<VectorMatchVo> queryRaw(QueryVectorBo queryBo) {
        // 调用底层向量服务召回
        return vectorStoreService.getQueryMatches(queryBo);
    }
}
```
