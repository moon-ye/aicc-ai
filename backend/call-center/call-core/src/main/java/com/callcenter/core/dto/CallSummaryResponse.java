package com.callcenter.core.dto;

public record CallSummaryResponse(
        String callId,
        String summaryText,
        String summaryStatus,
        String resultCode,
        String tags,
        String sourceType
) {
}
