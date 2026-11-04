package com.callcenter.core.dto;

import java.time.LocalDateTime;

public record TransferResultResponse(
        String callId,
        Integer attemptNo,
        Long targetAgentId,
        String targetExtensionNo,
        String transferStatus,
        String failureReason,
        String fallbackAction,
        LocalDateTime requestedAt,
        LocalDateTime completedAt
) {
}
