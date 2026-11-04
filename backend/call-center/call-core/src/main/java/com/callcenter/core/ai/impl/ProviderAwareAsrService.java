package com.callcenter.core.ai.impl;

import com.callcenter.common.exception.BusinessException;
import com.callcenter.common.exception.ErrorCode;
import com.callcenter.core.ai.AsrService;
import com.callcenter.core.ai.model.AsrResult;
import com.callcenter.core.ai.provider.ActiveProviderAware;
import com.callcenter.core.ai.provider.AsrProvider;
import com.callcenter.core.config.CoreProperties;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Primary
@Service
public class ProviderAwareAsrService implements AsrService, ActiveProviderAware {

    private final CoreProperties coreProperties;
    private final Map<String, AsrProvider> providers;

    public ProviderAwareAsrService(CoreProperties coreProperties, List<AsrProvider> providers) {
        this.coreProperties = coreProperties;
        this.providers = providers.stream().collect(Collectors.toMap(AsrProvider::providerName, Function.identity()));
    }

    @Override
    public AsrResult transcribe(String callId, byte[] audioPayload) {
        return selectProvider().transcribe(callId, audioPayload);
    }

    @Override
    public String activeProviderName() {
        return selectProvider().providerName();
    }

    @Override
    public boolean activeProviderIsMock() {
        return selectProvider().mockProvider();
    }

    private AsrProvider selectProvider() {
        String configured = normalize(coreProperties.getAsrProvider());
        AsrProvider provider = providers.get(configured);
        if (provider != null) {
            return provider;
        }
        AsrProvider fallback = providers.get("mock");
        if (fallback != null) {
            return fallback;
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "No ASR provider is available");
    }

    private String normalize(String provider) {
        return provider == null || provider.isBlank() ? "mock" : provider.trim().toLowerCase();
    }
}
