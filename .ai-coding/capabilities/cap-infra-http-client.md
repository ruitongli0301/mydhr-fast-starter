---
id: CAP-INFRA-HTTP-CLIENT
name: 统一外部 HTTP 接口调用底座
category: infra
update: 2026-08-30
tags: [OkHttpUtil, HttpClient, HTTP, 外部接口, 三方调用, REST, GET, POST]
---

# 能力名称: 统一外部 HTTP 调用底座 (OkHttpUtil)

## 1. 核心定位与适用场景
用于项目中所有与第三方系统（如微信开放平台、第三方 OCR、外部企业微信/钉钉/飞书、爬虫、大模型网关等）的 HTTP 通信。

- **解决痛点**：
  1. 避免各模块随意 `new OkHttpClient()` 或引入多个互不兼容的 HTTP Client 导致连接池泄漏；
  2. 统一分级超时控制（常规 API 10s vs 大模型/长流 120s）；
  3. 统一错误日志与 `ServiceException` 异常收敛，避免裸抛 `IOException`。

---

## 2. 核心调用契约 (Contract)

- **工具类全路径**：[`org.mydhr.common.core.utils.OkHttpUtil`](file:///d:/workspace/AI-WEB/mydhr-ai-agent/mydhr-common/mydhr-common-core/src/main/java/org/mydhr/common/core/utils/OkHttpUtil.java)

### 核心方法签名
```java
// 1. 发送 GET 请求 (支持 Query 参数拼接)
String doGet(String url);
String doGet(String url, Map<String, String> headers);
String doGet(String url, Map<String, String> headers, Map<String, Object> queryParams);

// 2. 发送 POST JSON 请求
String doPostJson(String url, String jsonParams);
String doPostJson(String url, Map<String, String> headers, String jsonParams);

// 3. 发送 POST 表单请求
String doPostForm(String url, Map<String, String> headers, Map<String, String> formParams);

// 4. 获取长耗时客户端 (如用于大模型/大文件流)
OkHttpClient getLongClient();
```

---

## 3. 反模式替代指引

| ❌ 禁止的反模式 | ✅ 统一推荐解法 |
| :--- | :--- |
| 在业务模块中编写私有 `HttpClientUtil` | 统一调用 `OkHttpUtil.doGet / doPostJson` |
| 使用全局统一超长 3000s 超时 | 区分 API 超时（10s）与长任务超时（120s） |
| 未捕获 `IOException` 导致接口抛出 500 未知异常 | `OkHttpUtil` 已自动统一封装为 `ServiceException` |

---

## 4. 黄金最小代码示例

```java
// 1. 发送带 Query 参数与 Header 的 GET 请求
Map<String, String> headers = Map.of("Authorization", "Bearer xxx");
Map<String, Object> query = Map.of("userId", 1001, "status", "ACTIVE");
String responseJson = OkHttpUtil.doGet("https://api.example.com/user/query", headers, query);

// 2. 发送 POST JSON 请求
String body = JsonUtils.toJsonString(requestParam);
String result = OkHttpUtil.doPostJson("https://api.example.com/submit", headers, body);
```
