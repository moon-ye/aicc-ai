package com.callcenter.core.service.impl;

import com.callcenter.core.dto.AiOutboundCallRequest;
import com.callcenter.core.dto.AiOutboundCallResponse;
import com.callcenter.core.dto.CallScenarioResponse;
import com.callcenter.core.service.AiOutboundService;
import com.callcenter.core.service.CallScenarioService;
import com.callcenter.core.service.CallService;
import org.springframework.stereotype.Service;

@Service
public class AiOutboundServiceImpl implements AiOutboundService {

    private final CallService callService;
    private final CallScenarioService callScenarioService;

    public AiOutboundServiceImpl(CallService callService, CallScenarioService callScenarioService) {
        this.callService = callService;
        this.callScenarioService = callScenarioService;
    }

    @Override
    public AiOutboundCallResponse startAiOutbound(AiOutboundCallRequest request) {
        String callId = callService.outbound(request.getCaller(), request.getCallee());
        CallScenarioResponse scenario = callScenarioService.getScenario(request.getScenarioId()).orElse(null);
        return new AiOutboundCallResponse(
                callId,
                scenario == null ? null : scenario.scenarioId(),
                scenario == null ? null : scenario.scenarioName(),
                scenario == null ? null : scenario.welcomeText()
        );
    }
}
