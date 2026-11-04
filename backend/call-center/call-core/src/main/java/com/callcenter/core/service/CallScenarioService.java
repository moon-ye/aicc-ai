package com.callcenter.core.service;

import com.callcenter.core.dto.CallScenarioCreateRequest;
import com.callcenter.core.dto.CallScenarioResponse;

import java.util.List;
import java.util.Optional;

public interface CallScenarioService {

    CallScenarioResponse createScenario(CallScenarioCreateRequest request);

    List<CallScenarioResponse> listEnabledScenarios();

    Optional<CallScenarioResponse> getScenario(Long scenarioId);
}
