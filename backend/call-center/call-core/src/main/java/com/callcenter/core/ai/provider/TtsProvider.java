package com.callcenter.core.ai.provider;

import com.callcenter.core.ai.TtsService;

public interface TtsProvider extends TtsService {

    String providerName();

    boolean mockProvider();
}
