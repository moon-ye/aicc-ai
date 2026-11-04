package com.callcenter.core.ai.impl;

import com.callcenter.core.ai.model.AsrResult;
import com.callcenter.core.ai.provider.AsrProvider;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class MockAsrServiceImpl implements AsrProvider {

    @Override
    public AsrResult transcribe(String callId, byte[] audioPayload) {
        String transcript = (audioPayload == null || audioPayload.length == 0)
                ? "mock_asr_empty_input"
                : new String(audioPayload, StandardCharsets.UTF_8);
        return new AsrResult(transcript, 0.98d, true);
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
