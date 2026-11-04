package com.callcenter.core.ai.provider;

public interface ActiveProviderAware {

    String activeProviderName();

    boolean activeProviderIsMock();
}
