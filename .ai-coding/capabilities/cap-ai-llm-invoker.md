---
id: CAP-AI-LLM-INVOKER
name: 统一大模型调用与多模型路由底座
category: ai
update: 2026-08-30
tags: [ILlmInvoker, LlmRequest, LlmResponse, 大模型, LLM, OpenAI, Qwen, DeepSeek, Langfuse, Token审计]
---

# 能力名称: 统一大模型调用底座 (ILlmInvoker)

## 1. 核心定位与适用场景
针对项目中招聘简历抽取、政策法规提取、知识库检索、对话 Agent 等场景，提供统一的大模型调用抽象层。

- **解决痛点**：
  1. 杜绝各模块重复手写 `ChatConfig.createOpenAiStreamClient(...)`、`chatModelService.selectModelByName(...)` 等样板代码；
  2. 内置**智能模型路由与分类降级（Fallback）**：模型未配置时自动按优先级降级，杜绝 NPE；
  3. 内置**深度思考模型（Thinking）控制**：默认关闭 reasoning 防止抽取任务超时；
  4. 内置**Langfuse 遥测与 Token 耗时审计**，全链路无侵入监控。

---

## 2. 核心调用契约 (Contract)

- **接口定义**：[`org.mydhr.service.ILlmInvoker`](file:///d:/workspace/AI-WEB/mydhr-ai-agent/mydhr-modules-api/mydhr-chat-api/src/main/java/org/mydhr/service/ILlmInvoker.java)
- **请求实体**：[`org.mydhr.domain.bo.LlmRequest`](file:///d:/workspace/AI-WEB/mydhr-ai-agent/mydhr-modules-api/mydhr-chat-api/src/main/java/org/mydhr/domain/bo/LlmRequest.java)
- **响应实体**：[`org.mydhr.domain.vo.LlmResponse`](file:///d:/workspace/AI-WEB/mydhr-ai-agent/mydhr-modules-api/mydhr-chat-api/src/main/java/org/mydhr/domain/vo/LlmResponse.java)

### 核心方法签名
```java
// 1. 最简同步调用 (使用系统默认推荐模型)
String chatSync(String prompt);

// 2. 指定模型同步调用
String chatSync(String prompt, String modelName);

// 3. 高级结构化同步调用 (支持 Fallback 分类、温度、Token 限制与 Trace 链路)
LlmResponse execute(LlmRequest request);

// 4. 流式调用
void executeStream(LlmRequest request, Consumer<String> chunkConsumer, Consumer<LlmResponse> completeConsumer);
```

---

## 3. 反模式替代指引

| ❌ 禁止的反模式 | ✅ 统一推荐解法 |
| :--- | :--- |
| 在业务 Service 中手动注入 `ChatModelMapper` 或 `ChatConfig` | 注入 `ILlmInvoker` 直接调用 |
| 手动用 `new OpenAiStreamClient()` 创建客户端 | `llmInvoker.execute(request)` 统一管理连接池与配置 |
| 遇到 Qwen3/DeepSeek-R1 抽取时产生上万字 reasoning 超时 | 设置 `LlmRequest.builder().enableThinking(false)` |
| 业务手写 Token 统计与上报 | `ILlmInvoker` 自动完成耗时统计与 Langfuse 遥测上报 |

---

## 4. 黄金最小代码示例

```java
@Service
@RequiredArgsConstructor
public class ResumeExtractorService {

    private final ILlmInvoker llmInvoker;

    public String extractResumeJson(String resumeText) {
        LlmRequest request = LlmRequest.builder()
                .prompt("请提取以下简历信息的 JSON:\n" + resumeText)
                .modelCategory("chat") // 自动匹配 chat 分类最高优先级模型 (如 qwen-max)
                .enableThinking(false) // 抽取场景关闭思考链，防止超时
                .temperature(0.1)      // 严谨抽取降低采样温度
                .build();

        LlmResponse response = llmInvoker.execute(request);
        if (!response.isSuccess()) {
            throw new ServiceException("简历抽取失败: " + response.getErrorMessage());
        }
        return response.getContent();
    }
}
```
