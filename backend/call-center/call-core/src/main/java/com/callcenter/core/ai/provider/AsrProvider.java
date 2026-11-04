package com.callcenter.core.ai.provider;

import com.callcenter.core.ai.AsrService;

public interface AsrProvider extends AsrService {

    String providerName();

    boolean mockProvider();
}
