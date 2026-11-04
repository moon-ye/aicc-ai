package com.callcenter.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.callcenter.common.exception.BusinessException;
import com.callcenter.common.exception.ErrorCode;
import com.callcenter.core.entity.Agent;
import com.callcenter.core.entity.AgentExtensionBinding;
import com.callcenter.core.entity.TransferResult;
import com.callcenter.core.mapper.AgentExtensionBindingMapper;
import com.callcenter.core.mapper.AgentMapper;
import com.callcenter.core.model.CallSession;
import com.callcenter.core.service.AgentRoutingService;
import com.callcenter.core.service.CallAssetService;
import com.callcenter.core.service.CallSessionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AgentRoutingServiceImpl implements AgentRoutingService {

    private static final String STATUS_ACTIVE = "active";

    private final AgentMapper agentMapper;
    private final AgentExtensionBindingMapper bindingMapper;
    private final CallSessionService callSessionService;
    private final CallAssetService callAssetService;

    public AgentRoutingServiceImpl(
            AgentMapper agentMapper,
            AgentExtensionBindingMapper bindingMapper,
            CallSessionService callSessionService,
            CallAssetService callAssetService
    ) {
        this.agentMapper = agentMapper;
        this.bindingMapper = bindingMapper;
        this.callSessionService = callSessionService;
        this.callAssetService = callAssetService;
    }

    @Override
    public AgentRoutingResult transferToAgent(String callId, Long targetAgentId) {
        if (callId == null || callId.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "callId must not be blank");
        }
        callSessionService.getSession(callId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "call session not found"));
        int attemptNo = nextAttemptNo(callId);
        LocalDateTime now = LocalDateTime.now();

        AgentExtensionBinding binding = targetAgentId != null
                ? findBindingByAgent(targetAgentId)
                : findAnyAvailableBinding();

        if (binding == null) {
            callSessionService.updateSessionStatus(callId, CallSession.STATUS_TRANSFER_FAILED);
            callAssetService.saveTransferResult(TransferResult.builder()
                    .callId(callId)
                    .attemptNo(attemptNo)
                    .targetAgentId(targetAgentId)
                    .transferStatus("failed")
                    .failureReason("no_available_agent")
                    .fallbackAction("continue_ai_flow")
                    .requestedAt(now)
                    .completedAt(now)
                    .build());
            throw new BusinessException(ErrorCode.BAD_REQUEST, "no available agent");
        }

        callSessionService.updateSessionStatus(callId, CallSession.STATUS_TRANSFERRED);
        callAssetService.saveTransferResult(TransferResult.builder()
                .callId(callId)
                .attemptNo(attemptNo)
                .targetAgentId(binding.getAgentId())
                .targetExtensionNo(binding.getExtensionNo())
                .transferStatus("success")
                .requestedAt(now)
                .completedAt(now)
                .build());
        return new AgentRoutingResult(
                callId,
                binding.getAgentId(),
                binding.getExtensionNo(),
                CallSession.STATUS_TRANSFERRED,
                true
        );
    }

    private AgentExtensionBinding findBindingByAgent(Long agentId) {
        Agent agent = agentMapper.selectById(agentId);
        if (agent == null || agent.getEnabled() == null || agent.getEnabled() != 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "agent is not available");
        }
        return bindingMapper.selectOne(new LambdaQueryWrapper<AgentExtensionBinding>()
                .eq(AgentExtensionBinding::getAgentId, agentId)
                .eq(AgentExtensionBinding::getBindingStatus, STATUS_ACTIVE)
                .last("limit 1"));
    }

    private AgentExtensionBinding findAnyAvailableBinding() {
        return bindingMapper.selectOne(new LambdaQueryWrapper<AgentExtensionBinding>()
                .eq(AgentExtensionBinding::getBindingStatus, STATUS_ACTIVE)
                .orderByAsc(AgentExtensionBinding::getAgentId)
                .last("limit 1"));
    }

    private int nextAttemptNo(String callId) {
        List<TransferResult> existing = callAssetService.listTransferResults(callId);
        if (existing.isEmpty()) {
            return 1;
        }
        Integer lastAttemptNo = existing.get(existing.size() - 1).getAttemptNo();
        return lastAttemptNo == null ? existing.size() + 1 : lastAttemptNo + 1;
    }
}
