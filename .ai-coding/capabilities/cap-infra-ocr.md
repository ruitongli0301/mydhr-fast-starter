---
id: CAP-INFRA-OCR
name: 公共多模态 OCR 识别底座
category: backend / ai
update: 2026-08-28
tags: [OCR, 图像识别, 身份证识别, 银行卡识别, 通用文字识别, OcrStrategyFactory, OcrClient]
---

# 能力名称: 公共多模态 OCR 识别底座 (Common OCR Service)

## 1. 核心定位与适用场景
- **解决什么问题**：各业务模块（入职、薪酬、合同、财务等）对于证件、卡片、扫描件的统一图像结构化识别与文本提取。
- **何时使用**：
  - 员工入职证件上传识别（身份证正反面）。
  - 工资卡/银行卡绑定与卡号校验。
  - 合同/发票/材料扫描件全文文字提取。

## 2. 核心调用契约 (Contract)
- **工厂基类**：`org.mydhr.common.ocr.strategy.OcrStrategyFactory`
- **核心客户端**：`org.mydhr.common.ocr.core.OcrClient`
- **支持场景与方法**：
  1. `recognizeIdCard(String imageUrl)` $\rightarrow$ 返回 `IdCardOcrResult` (姓名, 身份证号, 性别, 民族, 住址, 出生日期)
  2. `recognizeBankCard(String imageUrl)` $\rightarrow$ 返回 `BankCardOcrResult` (银行卡号, 银行名称, 卡类型)
  3. `recognizeGeneralText(String imageUrl)` $\rightarrow$ 返回拼接好的换行全文本 `String`

## 3. 反模式替代指引 (Anti-Patterns)
- ❌ **禁止**：业务模块私自引入腾讯云/阿里云/百度 OCR 原生 SDK 或硬编码 HTTP 请求外部 API。
- ❌ **禁止**：调用时不加 `try-catch`。OCR 受制于图片模糊、额度超限等外部不可控因素，必须做好降级与友好提示。

## 4. 黄金最小代码示例 (Minimal Skeleton)

```java
package org.mydhr.onboarding.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mydhr.common.ocr.core.OcrClient;
import org.mydhr.common.ocr.domain.IdCardOcrResult;
import org.mydhr.common.ocr.strategy.OcrStrategyFactory;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdCardVerificationServiceImpl {

    private final OcrStrategyFactory ocrStrategyFactory;

    public IdCardOcrResult verifyIdCard(String imageUrl) {
        try {
            OcrClient ocrClient = ocrStrategyFactory.getClient();
            return ocrClient.recognizeIdCard(imageUrl);
        } catch (Exception e) {
            log.error("OCR 识别身份证失败, url: {}", imageUrl, e);
            throw new RuntimeException("身份证图片识别失败，请确保图片清晰或手动录入");
        }
    }
}
```
