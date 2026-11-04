package com.callcenter.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.callcenter.common.exception.BusinessException;
import com.callcenter.common.exception.ErrorCode;
import com.callcenter.core.dto.CallScenarioCreateRequest;
import com.callcenter.core.dto.CallScenarioResponse;
import com.callcenter.core.entity.CallScenario;
import com.callcenter.core.mapper.CallScenarioMapper;
import com.callcenter.core.service.CallScenarioService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CallScenarioServiceImpl implements CallScenarioService {

    private final CallScenarioMapper callScenarioMapper;

    public CallScenarioServiceImpl(CallScenarioMapper callScenarioMapper) {
        this.callScenarioMapper = callScenarioMapper;
    }

    @Override
    public CallScenarioResponse createScenario(CallScenarioCreateRequest request) {
        CallScenario existing = callScenarioMapper.selectOne(new LambdaQueryWrapper<CallScenario>()
                .eq(CallScenario::getScenarioCode, request.getScenarioCode())
                .last("limit 1"));
        if (existing != null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "scenarioCode already exists");
        }
        CallScenario scenario = CallScenario.builder()
                .scenarioCode(request.getScenarioCode())
                .scenarioName(request.getScenarioName())
                .welcomeText(request.getWelcomeText())
                .transferEnabled(request.getTransferEnabled() == null ? 1 : request.getTransferEnabled())
                .enabled(request.getEnabled() == null ? 1 : request.getEnabled())
                .build();
        callScenarioMapper.insert(scenario);
        return toResponse(scenario);
    }

    @Override
    public List<CallScenarioResponse> listEnabledScenarios() {
        return callScenarioMapper.selectList(new LambdaQueryWrapper<CallScenario>()
                        .eq(CallScenario::getEnabled, 1)
                        .orderByAsc(CallScenario::getId))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public Optional<CallScenarioResponse> getScenario(Long scenarioId) {
        if (scenarioId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(callScenarioMapper.selectById(scenarioId)).map(this::toResponse);
    }

    private CallScenarioResponse toResponse(CallScenario scenario) {
        return new CallScenarioResponse(
                scenario.getId(),
                scenario.getScenarioCode(),
                scenario.getScenarioName(),
                scenario.getWelcomeText(),
                scenario.getTransferEnabled(),
                scenario.getEnabled()
        );
    }
}
