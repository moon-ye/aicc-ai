package com.callcenter.core.controller;

import com.callcenter.common.result.Result;
import com.callcenter.core.ai.provider.ActiveProviderAware;
import com.callcenter.core.dto.AiOutboundCallRequest;
import com.callcenter.core.dto.AiOutboundCallResponse;
import com.callcenter.core.dto.AiProviderStatusResponse;
import com.callcenter.core.dto.CallLogQueryRequest;
import com.callcenter.core.dto.CallLogResponse;
import com.callcenter.core.dto.CallRecordingResponse;
import com.callcenter.core.dto.CallScenarioCreateRequest;
import com.callcenter.core.dto.CallScenarioResponse;
import com.callcenter.core.dto.CallSummaryGenerateRequest;
import com.callcenter.core.dto.CallSummaryResponse;
import com.callcenter.core.dto.FreeSwitchRecordingCallbackRequest;
import com.callcenter.core.dto.FreeSwitchTransferCallbackRequest;
import com.callcenter.core.dto.OutboundCallRequest;
import com.callcenter.core.dto.OutboundCallResponse;
import com.callcenter.core.dto.TransferResultResponse;
import com.callcenter.core.dto.TransferToAgentRequest;
import com.callcenter.core.dto.TransferToAgentResponse;
import com.callcenter.core.entity.CallRecording;
import com.callcenter.core.entity.CallSummary;
import com.callcenter.core.entity.TransferResult;
import com.callcenter.core.service.AgentRoutingService;
import com.callcenter.core.service.AiOutboundService;
import com.callcenter.core.service.CallAssetService;
import com.callcenter.core.service.CallLogService;
import com.callcenter.core.service.CallScenarioService;
import com.callcenter.core.service.CallService;
import com.callcenter.core.service.CallSummaryService;
import com.callcenter.core.service.FreeSwitchCallbackService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/call")
public class CallController {

    private final CallService callService;
    private final CallLogService callLogService;
    private final AgentRoutingService agentRoutingService;
    private final FreeSwitchCallbackService freeSwitchCallbackService;
    private final CallAssetService callAssetService;
    private final CallSummaryService callSummaryService;
    private final CallScenarioService callScenarioService;
    private final AiOutboundService aiOutboundService;
    private final com.callcenter.core.ai.AsrService asrService;
    private final com.callcenter.core.ai.TtsService ttsService;
    private final com.callcenter.core.ai.LlmService llmService;

    public CallController(
            CallService callService,
            CallLogService callLogService,
            AgentRoutingService agentRoutingService,
            FreeSwitchCallbackService freeSwitchCallbackService,
            CallAssetService callAssetService,
            CallSummaryService callSummaryService,
            CallScenarioService callScenarioService,
            AiOutboundService aiOutboundService,
            com.callcenter.core.ai.AsrService asrService,
            com.callcenter.core.ai.TtsService ttsService,
            com.callcenter.core.ai.LlmService llmService
    ) {
        this.callService = callService;
        this.callLogService = callLogService;
        this.agentRoutingService = agentRoutingService;
        this.freeSwitchCallbackService = freeSwitchCallbackService;
        this.callAssetService = callAssetService;
        this.callSummaryService = callSummaryService;
        this.callScenarioService = callScenarioService;
        this.aiOutboundService = aiOutboundService;
        this.asrService = asrService;
        this.ttsService = ttsService;
        this.llmService = llmService;
    }

    @PostMapping("/outbound")
    public Result<OutboundCallResponse> outbound(@Valid @RequestBody OutboundCallRequest request) {
        String callId = callService.outbound(request.getCaller(), request.getCallee());
        return Result.success(new OutboundCallResponse(callId));
    }

    @PostMapping("/ai/outbound")
    public Result<AiOutboundCallResponse> aiOutbound(@Valid @RequestBody AiOutboundCallRequest request) {
        return Result.success(aiOutboundService.startAiOutbound(request));
    }

    @GetMapping("/log")
    public Result<List<CallLogResponse>> queryLogs(@Valid @ModelAttribute CallLogQueryRequest request) {
        return Result.success(callLogService.queryLogs(
                request.getPhone(),
                request.getStartTime(),
                request.getEndTime()
        ));
    }

    @GetMapping("/managed-log")
    public Result<List<CallLogResponse>> queryManagedLogs(@Valid @ModelAttribute CallLogQueryRequest request) {
        return Result.success(callLogService.queryLogs(
                request.getPhone(),
                request.getStartTime(),
                request.getEndTime()
        ));
    }

    @PostMapping("/transfer")
    public Result<TransferToAgentResponse> transfer(@Valid @RequestBody TransferToAgentRequest request) {
        AgentRoutingService.AgentRoutingResult result = agentRoutingService.transferToAgent(
                request.getCallId(),
                request.getTargetAgentId()
        );
        return Result.success(new TransferToAgentResponse(
                result.callId(),
                result.agentId(),
                result.extensionNo(),
                result.status(),
                result.success()
        ));
    }

    @GetMapping("/transfer-result")
    public Result<List<TransferResultResponse>> getTransferResults(@RequestParam String callId) {
        return Result.success(callAssetService.listTransferResults(callId).stream()
                .map(this::toTransferResultResponse)
                .toList());
    }

    @GetMapping("/recording")
    public Result<CallRecordingResponse> getRecording(@RequestParam String callId) {
        return Result.success(callAssetService.getRecording(callId).map(this::toRecordingResponse).orElse(null));
    }

    @GetMapping("/summary")
    public Result<CallSummaryResponse> getSummary(@RequestParam String callId) {
        return Result.success(callSummaryService.getSummary(callId).map(this::toSummaryResponse).orElse(null));
    }

    @PostMapping("/summary/generate")
    public Result<CallSummaryResponse> generateSummary(@Valid @RequestBody CallSummaryGenerateRequest request) {
        return Result.success(toSummaryResponse(callSummaryService.generateSummary(
                request.getCallId(),
                request.getTranscript()
        )));
    }

    @GetMapping("/scenario")
    public Result<List<CallScenarioResponse>> listScenarios() {
        return Result.success(callScenarioService.listEnabledScenarios());
    }

    @PostMapping("/scenario")
    public Result<CallScenarioResponse> createScenario(@Valid @RequestBody CallScenarioCreateRequest request) {
        return Result.success(callScenarioService.createScenario(request));
    }

    @GetMapping("/ai/provider-status")
    public Result<AiProviderStatusResponse> aiProviderStatus() {
        return Result.success(new AiProviderStatusResponse(
                providerNameOf(asrService),
                providerMockOf(asrService),
                providerNameOf(ttsService),
                providerMockOf(ttsService),
                providerNameOf(llmService),
                providerMockOf(llmService)
        ));
    }

    @PostMapping("/freeswitch/recording-callback")
    public Result<Void> recordingCallback(@Valid @RequestBody FreeSwitchRecordingCallbackRequest request) {
        freeSwitchCallbackService.saveRecording(
                request.getCallId(),
                request.getRecordingPath(),
                request.getResourceId(),
                request.getFormat(),
                request.getDurationSec(),
                request.getStatus()
        );
        return Result.success(null);
    }

    @PostMapping("/freeswitch/transfer-callback")
    public Result<Void> transferCallback(@Valid @RequestBody FreeSwitchTransferCallbackRequest request) {
        freeSwitchCallbackService.saveTransferResult(
                request.getCallId(),
                request.getAttemptNo(),
                request.getTargetAgentId(),
                request.getTargetExtensionNo(),
                request.getTransferStatus(),
                request.getFailureReason(),
                request.getFallbackAction(),
                request.getRequestedAt(),
                request.getCompletedAt()
        );
        return Result.success(null);
    }

    private String providerNameOf(Object service) {
        return service instanceof ActiveProviderAware providerAware
                ? providerAware.activeProviderName()
                : service.getClass().getSimpleName();
    }

    private boolean providerMockOf(Object service) {
        return service instanceof ActiveProviderAware providerAware && providerAware.activeProviderIsMock();
    }

    private CallRecordingResponse toRecordingResponse(CallRecording recording) {
        return new CallRecordingResponse(
                recording.getCallId(),
                recording.getRecordingPath(),
                recording.getResourceId(),
                recording.getFormat(),
                recording.getDurationSec(),
                recording.getStatus(),
                recording.getSourceType()
        );
    }

    private CallSummaryResponse toSummaryResponse(CallSummary summary) {
        return new CallSummaryResponse(
                summary.getCallId(),
                summary.getSummaryText(),
                summary.getSummaryStatus(),
                summary.getResultCode(),
                summary.getTags(),
                summary.getSourceType()
        );
    }

    private TransferResultResponse toTransferResultResponse(TransferResult transferResult) {
        return new TransferResultResponse(
                transferResult.getCallId(),
                transferResult.getAttemptNo(),
                transferResult.getTargetAgentId(),
                transferResult.getTargetExtensionNo(),
                transferResult.getTransferStatus(),
                transferResult.getFailureReason(),
                transferResult.getFallbackAction(),
                transferResult.getRequestedAt(),
                transferResult.getCompletedAt()
        );
    }
}
