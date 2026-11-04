package com.callcenter.core.ai.impl;

import com.callcenter.core.ai.model.LlmResult;
import com.callcenter.core.ai.provider.LlmProvider;
import org.springframework.stereotype.Service;

@Service
public class KeywordLlmServiceImpl implements LlmProvider {

    @Override
    public LlmResult generateReply(String callId, String transcript) {
        String normalized = transcript == null ? "" : transcript.trim().toLowerCase();
        boolean transfer = normalized.contains("agent")
                || normalized.contains("human")
                || normalized.contains("转人工");
        String intentCode = transfer ? "transfer_to_agent" : "collect_info";
        String replyText = transfer
                ? "Routing this call to a live agent."
                : "Captured your request and prepared the next step.";
        return new LlmResult(replyText, intentCode, transfer, false);
    }

    @Override
    public LlmResult summarizeCall(String callId, String content) {
        String normalized = content == null || content.isBlank() ? "no details" : content.trim();
        return new LlmResult("Summary: " + normalized, "call_summary", false, false);
    }

    @Override
    public String providerName() {
        return "keyword";
    }

    @Override
    public boolean mockProvider() {
        return false;
    }
}
