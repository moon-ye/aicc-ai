package com.callcenter.core.service.impl;

import com.callcenter.common.exception.BusinessException;
import com.callcenter.common.exception.ErrorCode;
import com.callcenter.core.ai.LlmService;
import com.callcenter.core.ai.model.LlmResult;
import com.callcenter.core.entity.CallRecord;
import com.callcenter.core.entity.CallSummary;
import com.callcenter.core.entity.TransferResult;
import com.callcenter.core.mapper.CallRecordMapper;
import com.callcenter.core.service.CallAssetService;
import com.callcenter.core.service.CallSummaryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

@Service
public class CallSummaryServiceImpl implements CallSummaryService {

    private final CallAssetService callAssetService;
    private final CallRecordMapper callRecordMapper;
    private final LlmService llmService;

    public CallSummaryServiceImpl(
            CallAssetService callAssetService,
            CallRecordMapper callRecordMapper,
            LlmService llmService
    ) {
        this.callAssetService = callAssetService;
        this.callRecordMapper = callRecordMapper;
        this.llmService = llmService;
    }

    @Override
    public CallSummary generateSummary(String callId, String transcript) {
        if (callId == null || callId.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "callId must not be blank");
        }
        CallRecord record = callRecordMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CallRecord>()
                        .eq(CallRecord::getCallId, callId)
                        .last("limit 1")
        );
        if (record == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "call record not found");
        }
        StringJoiner content = new StringJoiner(" | ");
        content.add("direction=" + directionOf(record.getCallType()));
        content.add("caller=" + record.getCaller());
        content.add("callee=" + record.getCallee());
        if (record.getHangupCause() != null) {
            content.add("hangup=" + record.getHangupCause());
        }
        if (record.getCallDuration() != null) {
            content.add("duration=" + record.getCallDuration() + "s");
        }
        if (transcript != null && !transcript.isBlank()) {
            content.add("transcript=" + transcript.trim());
        }
        List<TransferResult> transferResults = callAssetService.listTransferResults(callId);
        if (!transferResults.isEmpty()) {
            TransferResult latest = transferResults.get(transferResults.size() - 1);
            content.add("transfer=" + latest.getTransferStatus());
        }
        LlmResult llmResult = llmService.summarizeCall(callId, content.toString());
        return callAssetService.saveSummary(CallSummary.builder()
                .callId(callId)
                .summaryText(llmResult.replyText())
                .summaryStatus("success")
                .resultCode(llmResult.intentCode())
                .tags(tagsOf(record, transferResults))
                .sourceType(llmResult.mock() ? "mock" : "real")
                .build());
    }

    @Override
    public Optional<CallSummary> getSummary(String callId) {
        return callAssetService.getSummary(callId);
    }

    private String directionOf(Integer callType) {
        return callType != null && callType == 1 ? "inbound" : "outbound";
    }

    private String tagsOf(CallRecord record, List<TransferResult> transferResults) {
        StringJoiner tags = new StringJoiner(",");
        tags.add(directionOf(record.getCallType()));
        if (record.getCallDuration() != null && record.getCallDuration() > 0) {
            tags.add("completed");
        }
        if (!transferResults.isEmpty()) {
            tags.add("transfer_" + transferResults.get(transferResults.size() - 1).getTransferStatus());
        }
        return tags.toString();
    }
}
