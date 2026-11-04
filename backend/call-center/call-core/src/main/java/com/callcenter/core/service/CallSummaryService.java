package com.callcenter.core.service;

import com.callcenter.core.entity.CallSummary;

import java.util.Optional;

public interface CallSummaryService {

    CallSummary generateSummary(String callId, String transcript);

    Optional<CallSummary> getSummary(String callId);
}
