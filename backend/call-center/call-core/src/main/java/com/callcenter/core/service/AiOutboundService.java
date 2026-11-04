package com.callcenter.core.service;

import com.callcenter.core.dto.AiOutboundCallRequest;
import com.callcenter.core.dto.AiOutboundCallResponse;

public interface AiOutboundService {

    AiOutboundCallResponse startAiOutbound(AiOutboundCallRequest request);
}
