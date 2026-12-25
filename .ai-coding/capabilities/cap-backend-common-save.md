---
id: CAP-BACKEND-COMMON-SAVE
name: 后端通用保存与状态流转底座 (Common Save)
category: backend / persistence
update: 2026-09-01
tags: [保存, 提交, 新增, 修改, 审批, 状态流转, EntityHookProcessor, common-save, system/common/save]
---

# 能力名称: 后端通用保存与状态流转底座 (Common Save)

## 1. 核心定位与适用场景
- **解决什么问题**：统一接管单表及主从表的数据验证、权限校验、保存/更新逻辑与状态机流转。
- **何时使用**：标准业务实体的 CRUD 保存提交，通过实现 `EntityHookProcessor` 挂载业务钩子。

---

## 2. 核心调用契约 (Contract)

- **前端统一请求接口**：`POST /system/common/save`
- **后端扩展接口**：`org.mydhr.common.core.hook.EntityHookProcessor<T>`

```java
package org.mydhr.certificate.hook;

import org.mydhr.certificate.domain.entity.CertComplianceRule;
import org.mydhr.common.core.hook.EntityHookProcessor;
import org.springframework.stereotype.Component;

@Component
public class CertComplianceRuleHookProcessor implements EntityHookProcessor<CertComplianceRule> {

    @Override
    public String getEntityCode() {
        return "cert_compliance_rule";
    }

    @Override
    public void beforeSave(CertComplianceRule entity, boolean isUpdate) {
        // 保存前自定义校验与参数填充
        if (entity.getRiskLevel() == null) {
            entity.setRiskLevel("medium");
        }
    }

    @Override
    public void afterSave(CertComplianceRule entity, boolean isUpdate) {
        // 保存后联动处理或审计日志
    }
}
```

---

## 3. 黄金最小示例
```java
// 业务 Service 直接注入 ICommonSaveService 或实现 Hook 处理器
@Service
@RequiredArgsConstructor
public class ComplianceRuleServiceImpl implements IComplianceRuleService {
    private final CertComplianceRuleMapper ruleMapper;
    
    @Override
    public Long saveRule(CertComplianceRule rule) {
        if (rule.getId() == null) {
            ruleMapper.insert(rule);
        } else {
            ruleMapper.updateById(rule);
        }
        return rule.getId();
    }
}
```
