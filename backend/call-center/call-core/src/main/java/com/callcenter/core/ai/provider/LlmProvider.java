package com.callcenter.core.ai.provider;

import com.callcenter.core.ai.LlmService;

public interface LlmProvider extends LlmService {

    String providerName();

    boolean mockProvider();
}
