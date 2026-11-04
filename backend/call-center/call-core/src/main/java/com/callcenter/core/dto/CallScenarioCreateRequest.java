package com.callcenter.core.dto;

import jakarta.validation.constraints.NotBlank;

public class CallScenarioCreateRequest {

    @NotBlank(message = "scenarioCode must not be blank")
    private String scenarioCode;

    @NotBlank(message = "scenarioName must not be blank")
    private String scenarioName;

    private String welcomeText;

    private Integer transferEnabled;

    private Integer enabled;

    public String getScenarioCode() {
        return scenarioCode;
    }

    public void setScenarioCode(String scenarioCode) {
        this.scenarioCode = scenarioCode;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }

    public String getWelcomeText() {
        return welcomeText;
    }

    public void setWelcomeText(String welcomeText) {
        this.welcomeText = welcomeText;
    }

    public Integer getTransferEnabled() {
        return transferEnabled;
    }

    public void setTransferEnabled(Integer transferEnabled) {
        this.transferEnabled = transferEnabled;
    }

    public Integer getEnabled() {
        return enabled;
    }

    public void setEnabled(Integer enabled) {
        this.enabled = enabled;
    }
}
