package com.callcenter.core.ai.impl;

import com.callcenter.core.ai.model.AsrResult;
import com.callcenter.core.ai.provider.AsrProvider;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class KeywordAsrServiceImpl implements AsrProvider {

    @Override
    public AsrResult transcribe(String callId, byte[] audioPayload) {
        String transcript = audioPayload == null || audioPayload.length == 0
                ? "keyword_asr_empty_input"
                : new String(audioPayload, StandardCharsets.UTF_8).trim();
        return new AsrResult(transcript.isEmpty() ? "keyword_asr_empty_input" : transcript, 0.91d, false);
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
