package com.callcenter.core.dto;

import jakarta.validation.constraints.NotBlank;

public class AiOutboundCallRequest {

    @NotBlank(message = "caller must not be blank")
    private String caller;

    @NotBlank(message = "callee must not be blank")
    private String callee;

    private Long scenarioId;

    public String getCaller() {
        return caller;
    }

    public void setCaller(String caller) {
        this.caller = caller;
    }

    public String getCallee() {
        return callee;
    }

    public void setCallee(String callee) {
        this.callee = callee;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
    }
}
