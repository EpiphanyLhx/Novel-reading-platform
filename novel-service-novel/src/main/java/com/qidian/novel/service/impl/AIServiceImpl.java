package com.qidian.novel.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qidian.novel.dto.AIContinueRequest;
import com.qidian.novel.dto.AIContinueResponse;
import com.qidian.novel.dto.AITestRequest;
import com.qidian.novel.service.AIService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AIServiceImpl implements AIService {

    private static final Logger log = LoggerFactory.getLogger(AIServiceImpl.class);
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 请求超时配置（毫秒）
    private static final int CONNECT_TIMEOUT = 10000;
    private static final int READ_TIMEOUT = 120000;

    public AIServiceImpl() {
        // 配置超时
        restTemplate.setRequestFactory(new org.springframework.http.client.SimpleClientHttpRequestFactory() {{
            setConnectTimeout(CONNECT_TIMEOUT);
            setReadTimeout(READ_TIMEOUT);
        }});
    }

    @Override
    public AIContinueResponse generateContinue(AIContinueRequest request) {
        validateRequest(request);

        try {
            String systemPrompt = buildSystemPrompt();
            String userPrompt = buildUserPrompt(request.getContext());

            Map<String, Object> requestBody = buildRequestBody(
                request.getModel(), systemPrompt, userPrompt,
                request.getTemperature(), request.getMaxTokens()
            );

            String responseJson = callLLMApi(request.getEndpoint(), request.getApiKey(), requestBody);
            String generatedText = extractContent(responseJson);

            if (generatedText == null || generatedText.trim().isEmpty()) {
                throw new RuntimeException("AI返回内容为空，请调整参数后重试");
            }

            return AIContinueResponse.of(generatedText.trim());

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI续写失败", e);
            throw new RuntimeException("AI续写失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> testConnection(AITestRequest request) {
        try {
            Map<String, Object> requestBody = buildRequestBody(
                request.getModel(),
                "你是一个助手。",
                "请回复'连接成功'这四个字。",
                0.1, 50
            );

            String responseJson = callLLMApi(request.getEndpoint(), request.getApiKey(), requestBody);
            String content = extractContent(responseJson);

            Map<String, Object> result = new HashMap<>();
            if (content != null && !content.trim().isEmpty()) {
                result.put("success", true);
                result.put("message", "连接成功！模型: " + request.getModel() + "，响应正常");
            } else {
                result.put("success", false);
                result.put("message", "API返回了空内容");
            }
            return result;

        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            String msg = e.getMessage() != null ? e.getMessage() : "未知错误";
            if (msg.contains("401") || msg.contains("403")) {
                result.put("message", "认证失败，请检查API密钥是否正确");
            } else if (msg.contains("404")) {
                String endpoint = request.getEndpoint() != null ? request.getEndpoint() : "(空)";
                String model = request.getModel() != null ? request.getModel() : "(空)";
                result.put("message", "端点返回404，请逐项检查：\n"
                    + "① API地址是否正确 → 当前: " + endpoint + "\n"
                    + "② 模型名称是否存在 → 当前: " + model + "\n"
                    + "③ 常见端点格式参考：\n"
                    + "   OpenAI:     https://api.openai.com/v1/chat/completions\n"
                    + "   DeepSeek:   https://api.deepseek.com/v1/chat/completions\n"
                    + "   通义千问:   https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions\n"
                    + "   智谱GLM:    https://open.bigmodel.cn/api/paas/v4/chat/completions\n"
                    + "   Moonshot:   https://api.moonshot.cn/v1/chat/completions\n"
                    + "   硅基流动:   https://api.siliconflow.cn/v1/chat/completions\n"
                    + "原始错误: " + msg);
            } else if (msg.contains("timeout") || msg.contains("time out")) {
                result.put("message", "连接超时，请检查网络或端点地址");
            } else {
                result.put("message", "连接失败: " + msg);
            }
            return result;
        }
    }

    // ========== 私有方法 ==========

    private void validateRequest(AIContinueRequest request) {
        if (request.getApiKey() == null || request.getApiKey().trim().isEmpty()) {
            throw new RuntimeException("API密钥不能为空");
        }
        if (request.getEndpoint() == null || request.getEndpoint().trim().isEmpty()) {
            throw new RuntimeException("API端点不能为空");
        }
        if (request.getModel() == null || request.getModel().trim().isEmpty()) {
            throw new RuntimeException("模型名称不能为空");
        }
        if (request.getTemperature() < 0 || request.getTemperature() > 2.0) {
            throw new RuntimeException("创意度参数超出范围(0.1-2.0)");
        }
        if (request.getMaxTokens() < 50 || request.getMaxTokens() > 8000) {
            throw new RuntimeException("续写字数参数超出范围(50-8000 tokens)");
        }
    }

    private String buildSystemPrompt() {
        return "你是一位专业的小说作家，擅长各种文学风格和体裁。你的任务是：\n" +
               "1. 根据用户提供的小说上下文，创作自然流畅的续写内容\n" +
               "2. 保持与原文一致的风格、语气和叙事视角\n" +
               "3. 合理推进剧情，保持人物性格的一致性\n" +
               "4. 语言优美，描写生动，注重细节\n" +
               "5. 直接输出续写正文，不要添加任何解释、前言或后记\n" +
               "6. 不要重复上下文已有的内容";
    }

    private String buildUserPrompt(String context) {
        if (context == null || context.trim().isEmpty()) {
            return "请开始创作一部小说的开头部分。";
        }
        // 限制上下文长度，取最后2000字符
        String trimmed = context.length() > 2000
            ? "(前文省略)..." + context.substring(context.length() - 2000)
            : context;
        return "以下是小说的当前内容，请根据上下文进行续写：\n\n" + trimmed + "\n\n请继续写下去：";
    }

    private Map<String, Object> buildRequestBody(String model, String systemPrompt,
                                                  String userPrompt, double temperature, int maxTokens) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);

        List<Map<String, String>> messages = new ArrayList<>();

        Map<String, String> sysMsg = new LinkedHashMap<>();
        sysMsg.put("role", "system");
        sysMsg.put("content", systemPrompt);
        messages.add(sysMsg);

        Map<String, String> userMsg = new LinkedHashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userPrompt);
        messages.add(userMsg);

        body.put("messages", messages);
        body.put("temperature", temperature);
        body.put("max_tokens", Math.max(maxTokens, 100));
        body.put("top_p", 0.9);
        body.put("stream", false);

        return body;
    }

    private String callLLMApi(String endpoint, String apiKey, Map<String, Object> body) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey.trim());

            String jsonBody;
            try {
                jsonBody = objectMapper.writeValueAsString(body);
            } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
                throw new RuntimeException("序列化请求体失败: " + e.getMessage(), e);
            }
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            log.info("Calling LLM API: {}", endpoint);
            ResponseEntity<String> response = restTemplate.exchange(
                endpoint, HttpMethod.POST, entity, String.class
            );

            if (response.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("API返回非200状态码: " + response.getStatusCode());
            }

            return response.getBody();
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            String errBody = e.getResponseBodyAsString();
            log.error("LLM API客户端错误 [{}] URL={}: {}", e.getStatusCode(), endpoint, errBody);
            // 尝试提取API返回的错误信息
            try {
                JsonNode node = objectMapper.readTree(errBody);
                JsonNode err = node.path("error");
                String msg = err.path("message").asText();
                if (!msg.isEmpty()) {
                    throw new RuntimeException("API错误(" + e.getStatusCode() + "): " + msg);
                }
            } catch (Exception parseErr) { /* ignore */ }
            String detail = errBody != null && errBody.length() > 300
                ? errBody.substring(0, 300) + "..."
                : (errBody != null ? errBody : "无响应体");
            throw new RuntimeException("API请求失败(" + e.getStatusCode() + ") URL=" + endpoint + " | " + detail);
        } catch (org.springframework.web.client.ResourceAccessException e) {
            log.error("LLM API连接失败", e);
            throw new RuntimeException("无法连接到API端点，请检查网络和地址: " + e.getMessage());
        }
    }

    private String extractContent(String responseJson) {
        try {
            JsonNode root = objectMapper.readTree(responseJson);
            // OpenAI 兼容格式: choices[0].message.content
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode message = choices.get(0).path("message");
                String content = message.path("content").asText();
                if (content != null && !content.isEmpty()) {
                    return content;
                }
            }
            // 尝试其他格式: data.content
            String content = root.path("data").path("content").asText();
            if (content != null && !content.isEmpty()) {
                return content;
            }
            // 尝试: output.text
            content = root.path("output").path("text").asText();
            if (content != null && !content.isEmpty()) {
                return content;
            }
            log.warn("Unable to extract content from response: {}", responseJson.substring(0, Math.min(500, responseJson.length())));
            return null;
        } catch (Exception e) {
            log.error("解析AI响应失败", e);
            return null;
        }
    }
}
