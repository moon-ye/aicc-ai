package com.callcenter.core.ai.impl;

import com.callcenter.core.ai.model.TtsResult;
import com.callcenter.core.ai.provider.TtsProvider;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class KeywordTtsServiceImpl implements TtsProvider {

    @Override
    public TtsResult synthesize(String callId, String text) {
        String normalized = text == null || text.isBlank() ? "keyword_tts_empty_text" : text.trim();
        return new TtsResult(normalized, normalized.getBytes(StandardCharsets.UTF_8), "audio/wav", false);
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
