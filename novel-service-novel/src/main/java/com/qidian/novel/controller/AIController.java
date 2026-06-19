package com.qidian.novel.controller;

import com.qidian.common.dto.Result;
import com.qidian.novel.dto.AIContinueRequest;
import com.qidian.novel.dto.AIContinueResponse;
import com.qidian.novel.dto.AITestRequest;
import com.qidian.novel.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/novel/ai")
public class AIController {

    @Autowired
    private AIService aiService;

    /**
     * AI续写接口
     */
    @PostMapping("/continue")
    public Result<AIContinueResponse> continueWriting(@RequestBody AIContinueRequest request) {
        try {
            AIContinueResponse response = aiService.generateContinue(request);
            return Result.ok(response);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 连通性验证接口
     */
    @PostMapping("/test-connection")
    public Result<Map<String, Object>> testConnection(@RequestBody AITestRequest request) {
        try {
            Map<String, Object> result = aiService.testConnection(request);
            return Result.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new java.util.HashMap<>();
            error.put("success", false);
            error.put("message", "验证失败: " + e.getMessage());
            return Result.ok(error);
        }
    }
}
