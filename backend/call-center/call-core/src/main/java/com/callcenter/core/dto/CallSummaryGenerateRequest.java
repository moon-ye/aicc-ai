package com.callcenter.core.dto;

import jakarta.validation.constraints.NotBlank;

public class CallSummaryGenerateRequest {

    @NotBlank(message = "callId must not be blank")
    private String callId;

    private String transcript;

    public String getCallId() {
        return callId;
    }

    public void setCallId(String callId) {
        this.callId = callId;
    }

    public String getTranscript() {
        return transcript;
    }

    public void setTranscript(String transcript) {
        this.transcript = transcript;
    }
}
