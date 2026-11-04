package com.callcenter.core.dto;

public record AiProviderStatusResponse(
        String asrProvider,
        boolean asrMock,
        String ttsProvider,
        boolean ttsMock,
        String llmProvider,
        boolean llmMock
) {
}
