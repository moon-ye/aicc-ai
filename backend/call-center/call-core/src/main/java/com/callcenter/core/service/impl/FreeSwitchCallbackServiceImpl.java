package com.callcenter.core.service.impl;

import com.callcenter.common.exception.BusinessException;
import com.callcenter.common.exception.ErrorCode;
import com.callcenter.core.entity.CallRecording;
import com.callcenter.core.entity.TransferResult;
import com.callcenter.core.model.CallSession;
import com.callcenter.core.service.CallAssetService;
import com.callcenter.core.service.CallSessionService;
import com.callcenter.core.service.FreeSwitchCallbackService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FreeSwitchCallbackServiceImpl implements FreeSwitchCallbackService {

    private static final String SOURCE_TYPE_FREESWITCH = "freeswitch";
    private static final String STATUS_SUCCESS = "success";
    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_FAILED = "failed";
    private static final String STATUS_TIMEOUT = "timeout";
    private static final String STATUS_CANCELLED = "cancelled";

    private final CallAssetService callAssetService;
    private final CallSessionService callSessionService;

    public FreeSwitchCallbackServiceImpl(CallAssetService callAssetService, CallSessionService callSessionService) {
        this.callAssetService = callAssetService;
        this.callSessionService = callSessionService;
    }

    @Override
    public CallRecording saveRecording(
            String callId,
            String recordingPath,
            String resourceId,
            String format,
            Integer durationSec,
            String status
    ) {
        validateCallId(callId);
        if (isBlank(recordingPath) && isBlank(resourceId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "recordingPath/resourceId must not be blank");
        }
        return callAssetService.saveRecording(CallRecording.builder()
                .callId(callId)
                .recordingPath(trimToNull(recordingPath))
                .resourceId(trimToNull(resourceId))
                .format(trimToNull(format))
                .durationSec(durationSec)
                .status(defaultIfBlank(status, STATUS_SUCCESS))
                .sourceType(SOURCE_TYPE_FREESWITCH)
                .build());
    }

    @Override
    public TransferResult saveTransferResult(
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
        validateCallId(callId);
        String normalizedStatus = defaultIfBlank(transferStatus, STATUS_SUCCESS);
        TransferResult result = callAssetService.saveTransferResult(TransferResult.builder()
                .callId(callId)
                .attemptNo(attemptNo)
                .targetAgentId(targetAgentId)
                .targetExtensionNo(trimToNull(targetExtensionNo))
                .transferStatus(normalizedStatus)
                .failureReason(trimToNull(failureReason))
                .fallbackAction(trimToNull(fallbackAction))
                .requestedAt(requestedAt)
                .completedAt(completedAt)
                .build());
        syncSessionStatus(callId, normalizedStatus);
        return result;
    }

    private void syncSessionStatus(String callId, String transferStatus) {
        callSessionService.getSession(callId).ifPresent(session ->
                callSessionService.updateSessionStatus(callId, sessionStatusOf(transferStatus)));
    }

    private String sessionStatusOf(String transferStatus) {
        if (STATUS_PENDING.equalsIgnoreCase(transferStatus)) {
            return CallSession.STATUS_TRANSFER_PENDING;
        }
        if (STATUS_SUCCESS.equalsIgnoreCase(transferStatus)) {
            return CallSession.STATUS_TRANSFERRED;
        }
        if (STATUS_FAILED.equalsIgnoreCase(transferStatus)
                || STATUS_TIMEOUT.equalsIgnoreCase(transferStatus)
                || STATUS_CANCELLED.equalsIgnoreCase(transferStatus)) {
            return CallSession.STATUS_TRANSFER_FAILED;
        }
        return CallSession.STATUS_TRANSFER_PENDING;
    }

    private void validateCallId(String callId) {
        if (isBlank(callId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "callId must not be blank");
        }
    }

    private String defaultIfBlank(String value, String fallback) {
        return isBlank(value) ? fallback : value.trim();
    }

    private String trimToNull(String value) {
        if (isBlank(value)) {
            return null;
        }
        return value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
