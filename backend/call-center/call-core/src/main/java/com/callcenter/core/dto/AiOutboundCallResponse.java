package com.callcenter.core.dto;

public record AiOutboundCallResponse(
        String callId,
        Long scenarioId,
        String scenarioName,
        String welcomeText
) {
}
