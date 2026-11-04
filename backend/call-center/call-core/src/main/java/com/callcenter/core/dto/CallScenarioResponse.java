package com.callcenter.core.dto;

public record CallScenarioResponse(
        Long scenarioId,
        String scenarioCode,
        String scenarioName,
        String welcomeText,
        Integer transferEnabled,
        Integer enabled
) {
}
