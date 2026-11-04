package com.callcenter.core.ai.impl;

import com.callcenter.core.ai.model.TtsResult;
import com.callcenter.core.ai.provider.TtsProvider;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class MockTtsServiceImpl implements TtsProvider {

    @Override
    public TtsResult synthesize(String callId, String text) {
        String normalizedText = text == null || text.isBlank() ? "mock_tts_empty_text" : text;
        return new TtsResult(
                normalizedText,
                normalizedText.getBytes(StandardCharsets.UTF_8),
                "mock/pcm",
                true
        );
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
