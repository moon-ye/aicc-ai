package com.callcenter.core.ai.impl;

import com.callcenter.common.exception.BusinessException;
import com.callcenter.common.exception.ErrorCode;
import com.callcenter.core.ai.LlmService;
import com.callcenter.core.ai.model.LlmResult;
import com.callcenter.core.ai.provider.ActiveProviderAware;
import com.callcenter.core.ai.provider.LlmProvider;
import com.callcenter.core.config.CoreProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Primary
@Service
public class ProviderAwareLlmService implements LlmService, ActiveProviderAware {

    private final CoreProperties coreProperties;
    private final Map<String, LlmProvider> providers;

    public ProviderAwareLlmService(CoreProperties coreProperties, List<LlmProvider> providers) {
        this.coreProperties = coreProperties;
        this.providers = providers.stream().collect(Collectors.toMap(LlmProvider::providerName, Function.identity()));
    }

    @Override
    public LlmResult generateReply(String callId, String transcript) {
        return selectProvider().generateReply(callId, transcript);
    }

    @Override
    public LlmResult summarizeCall(String callId, String content) {
        return selectProvider().summarizeCall(callId, content);
    }

    @Override
    public String activeProviderName() {
        return selectProvider().providerName();
    }

    @Override
    public boolean activeProviderIsMock() {
        return selectProvider().mockProvider();
    }

    private LlmProvider selectProvider() {
        String configured = normalize(coreProperties.getLlmProvider());
        LlmProvider provider = providers.get(configured);
        if (provider != null) {
            return provider;
        }
        LlmProvider fallback = providers.get("mock");
        if (fallback != null) {
            return fallback;
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "No LLM provider is available");
    }

    private String normalize(String provider) {
        return provider == null || provider.isBlank() ? "mock" : provider.trim().toLowerCase();
    }
}
