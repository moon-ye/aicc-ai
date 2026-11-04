package com.callcenter.core.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class FreeSwitchTransferCallbackRequest {

    @NotBlank(message = "callId must not be blank")
    private String callId;

    private Integer attemptNo;

    private Long targetAgentId;

    private String targetExtensionNo;

    @NotBlank(message = "transferStatus must not be blank")
    private String transferStatus;

    private String failureReason;

    private String fallbackAction;

    private LocalDateTime requestedAt;

    private LocalDateTime completedAt;

    public String getCallId() {
        return callId;
    }

    public void setCallId(String callId) {
        this.callId = callId;
    }

    public Integer getAttemptNo() {
        return attemptNo;
    }

    public void setAttemptNo(Integer attemptNo) {
        this.attemptNo = attemptNo;
    }

    public Long getTargetAgentId() {
        return targetAgentId;
    }

    public void setTargetAgentId(Long targetAgentId) {
        this.targetAgentId = targetAgentId;
    }

    public String getTargetExtensionNo() {
        return targetExtensionNo;
    }

    public void setTargetExtensionNo(String targetExtensionNo) {
        this.targetExtensionNo = targetExtensionNo;
    }

    public String getTransferStatus() {
        return transferStatus;
    }

    public void setTransferStatus(String transferStatus) {
        this.transferStatus = transferStatus;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public String getFallbackAction() {
        return fallbackAction;
    }

    public void setFallbackAction(String fallbackAction) {
        this.fallbackAction = fallbackAction;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
