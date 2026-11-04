package com.callcenter.core.ai.impl;

import com.callcenter.core.ai.model.LlmResult;
import com.callcenter.core.ai.provider.LlmProvider;
import org.springframework.stereotype.Service;

@Service
public class MockLlmServiceImpl implements LlmProvider {

    @Override
    public LlmResult generateReply(String callId, String transcript) {
        String normalizedTranscript = transcript == null || transcript.isBlank()
                ? "mock_transcript_empty"
                : transcript;
        String intentCode = normalizedTranscript.toLowerCase().contains("transfer")
                || normalizedTranscript.contains("转人工")
                ? "transfer_to_agent"
                : "collect_info";
        boolean transferToHuman = "transfer_to_agent".equals(intentCode);
        String replyText = transferToHuman
                ? "Mock routing to live agent."
                : "Mock reply generated for the current call.";
        return new LlmResult(replyText, intentCode, transferToHuman, true);
    }

    @Override
    public LlmResult summarizeCall(String callId, String content) {
        String normalized = content == null || content.isBlank() ? "empty_call" : content;
        return new LlmResult("mock_summary: " + normalized, "call_summary", false, true);
    }

    @Override
    public String providerName() {
        return "mock";
    }

    @Override
    public boolean mockProvider() {
        return true;
    }
}
