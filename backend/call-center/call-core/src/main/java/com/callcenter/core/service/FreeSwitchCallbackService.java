package com.callcenter.core.service;

import com.callcenter.core.entity.CallRecording;
import com.callcenter.core.entity.TransferResult;

import java.time.LocalDateTime;

public interface FreeSwitchCallbackService {

    CallRecording saveRecording(
            String callId,
            String recordingPath,
            String resourceId,
            String format,
            Integer durationSec,
            String status
    );

    TransferResult saveTransferResult(
            String callId,
            Integer attemptNo,
            Long targetAgentId,
            String targetExtensionNo,
            String transferStatus,
            String failureReason,
            String fallbackAction,
            LocalDateTime requestedAt,
            LocalDateTime completedAt
    );
}
