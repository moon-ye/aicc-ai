package com.callcenter.core.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 第一期核心模块基础配置。
 */
@ConfigurationProperties(prefix = "call.core")
public class CoreProperties {

    private boolean mockFsEnabled = true;
    private boolean mockAiEnabled = true;
    private String asrProvider = "mock";
    private String ttsProvider = "mock";
    private String llmProvider = "mock";

    /**
     * 获取是否允许在缺少 FS 配置时以降级模式启动。
     *
     * @return mock fs flag
     */
    public boolean isMockFsEnabled() {
        return mockFsEnabled;
    }

    /**
     * 设置是否允许在缺少 FS 配置时以降级模式启动。
     *
     * @param mockFsEnabled mock fs flag
     */
    public void setMockFsEnabled(boolean mockFsEnabled) {
        this.mockFsEnabled = mockFsEnabled;
    }

    public boolean isMockAiEnabled() {
        return mockAiEnabled;
    }

    public void setMockAiEnabled(boolean mockAiEnabled) {
        this.mockAiEnabled = mockAiEnabled;
    }

    public String getAsrProvider() {
        return asrProvider;
    }

    public void setAsrProvider(String asrProvider) {
        this.asrProvider = asrProvider;
    }

    public String getTtsProvider() {
        return ttsProvider;
    }

    public void setTtsProvider(String ttsProvider) {
        this.ttsProvider = ttsProvider;
    }

    public String getLlmProvider() {
        return llmProvider;
    }

    public void setLlmProvider(String llmProvider) {
        this.llmProvider = llmProvider;
    }
}
