package com.qidian.novel.service;

import com.qidian.novel.dto.AIContinueRequest;
import com.qidian.novel.dto.AIContinueResponse;
import com.qidian.novel.dto.AITestRequest;

import java.util.Map;

public interface AIService {
    AIContinueResponse generateContinue(AIContinueRequest request);
    Map<String, Object> testConnection(AITestRequest request);
}
