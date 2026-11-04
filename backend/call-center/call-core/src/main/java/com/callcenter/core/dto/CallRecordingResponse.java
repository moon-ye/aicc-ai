package com.callcenter.core.dto;

public record CallRecordingResponse(
        String callId,
        String recordingPath,
        String resourceId,
        String format,
        Integer durationSec,
        String status,
        String sourceType
) {
}
