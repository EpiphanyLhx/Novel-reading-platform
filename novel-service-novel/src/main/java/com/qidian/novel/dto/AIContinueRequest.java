package com.qidian.novel.dto;

public class AIContinueRequest {
    private String context;
    private double temperature;
    private int maxTokens;
    private String apiKey;
    private String endpoint;
    private String model;

    public String getContext() { return context; }
    public void setContext(String context) { this.context = context; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public int getMaxTokens() { return maxTokens; }
    public void setMaxTokens(int maxTokens) { this.maxTokens = maxTokens; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
}
