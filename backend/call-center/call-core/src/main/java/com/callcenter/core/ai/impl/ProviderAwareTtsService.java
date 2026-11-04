package com.callcenter.core.ai.impl;

import com.callcenter.common.exception.BusinessException;
import com.callcenter.common.exception.ErrorCode;
import com.callcenter.core.ai.TtsService;
import com.callcenter.core.ai.model.TtsResult;
import com.callcenter.core.ai.provider.ActiveProviderAware;
import com.callcenter.core.ai.provider.TtsProvider;
import com.callcenter.core.config.CoreProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Primary
@Service
public class ProviderAwareTtsService implements TtsService, ActiveProviderAware {

    private final CoreProperties coreProperties;
    private final Map<String, TtsProvider> providers;

    public ProviderAwareTtsService(CoreProperties coreProperties, List<TtsProvider> providers) {
        this.coreProperties = coreProperties;
        this.providers = providers.stream().collect(Collectors.toMap(TtsProvider::providerName, Function.identity()));
    }

    @Override
    public TtsResult synthesize(String callId, String text) {
        return selectProvider().synthesize(callId, text);
    }

    @Override
    public String activeProviderName() {
        return selectProvider().providerName();
    }

    @Override
    public boolean activeProviderIsMock() {
        return selectProvider().mockProvider();
    }

    private TtsProvider selectProvider() {
        String configured = normalize(coreProperties.getTtsProvider());
        TtsProvider provider = providers.get(configured);
        if (provider != null) {
            return provider;
        }
        TtsProvider fallback = providers.get("mock");
        if (fallback != null) {
            return fallback;
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "No TTS provider is available");
    }

    private String normalize(String provider) {
        return provider == null || provider.isBlank() ? "mock" : provider.trim().toLowerCase();
    }
}
