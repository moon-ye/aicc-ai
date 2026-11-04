package com.callcenter.core.controller;

import com.callcenter.common.exception.BusinessException;
import com.callcenter.common.exception.ErrorCode;
import com.callcenter.core.dto.AiOutboundCallResponse;
import com.callcenter.core.dto.CallLogResponse;
import com.callcenter.core.dto.CallScenarioResponse;
import com.callcenter.core.dto.CallSummaryResponse;
import com.callcenter.core.dto.TransferResultResponse;
import com.callcenter.core.model.CallSession;
import com.callcenter.core.service.AgentRoutingService;
import com.callcenter.core.service.AiOutboundService;
import com.callcenter.core.service.CallAssetService;
import com.callcenter.core.service.CallLogService;
import com.callcenter.core.service.CallScenarioService;
import com.callcenter.core.service.CallService;
import com.callcenter.core.service.CallSummaryService;
import com.callcenter.core.service.FreeSwitchCallbackService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CallController.class)
class CallControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CallService callService;

    @MockBean
    private CallLogService callLogService;

    @MockBean
    private AgentRoutingService agentRoutingService;

    @MockBean
    private FreeSwitchCallbackService freeSwitchCallbackService;

    @MockBean
    private CallAssetService callAssetService;

    @MockBean
    private CallSummaryService callSummaryService;

    @MockBean
    private CallScenarioService callScenarioService;

    @MockBean
    private AiOutboundService aiOutboundService;

    @MockBean(name = "asrService")
    private com.callcenter.core.ai.AsrService asrService;

    @MockBean(name = "ttsService")
    private com.callcenter.core.ai.TtsService ttsService;

    @MockBean(name = "llmService")
    private com.callcenter.core.ai.LlmService llmService;

    @Test
    void outbound_returns_success_result() throws Exception {
        when(callService.outbound(eq("1000"), eq("1001"))).thenReturn("job-123");

        mockMvc.perform(post("/api/call/outbound")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"caller":"1000","callee":"1001"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.callId").value("job-123"));
    }

    @Test
    void outbound_returns_internal_error_when_service_fails() throws Exception {
        when(callService.outbound(eq("1000"), eq("1001")))
                .thenThrow(new BusinessException(ErrorCode.INTERNAL_ERROR, "mock fs error"));

        mockMvc.perform(post("/api/call/outbound")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"caller":"1000","callee":"1001"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("mock fs error"));
    }

    @Test
    void query_logs_returns_result_list() throws Exception {
        when(callLogService.queryLogs(eq("1000"), isNull(), isNull())).thenReturn(List.of(
                new CallLogResponse(
                        "call-1",
                        "outbound",
                        "1000",
                        "1001",
                        LocalDateTime.of(2026, 3, 17, 18, 0, 0),
                        LocalDateTime.of(2026, 3, 17, 18, 0, 20),
                        20,
                        "NORMAL_CLEARING"
                )
        ));

        mockMvc.perform(get("/api/call/log").param("phone", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].callId").value("call-1"));
    }

    @Test
    void transfer_returns_success_result() throws Exception {
        when(agentRoutingService.transferToAgent(eq("call-123"), eq(7L)))
                .thenReturn(new AgentRoutingService.AgentRoutingResult(
                        "call-123",
                        7L,
                        "1007",
                        CallSession.STATUS_TRANSFERRED,
                        true
                ));

        mockMvc.perform(post("/api/call/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"callId":"call-123","targetAgentId":7}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("transferred"));
    }

    @Test
    void transfer_result_query_returns_list() throws Exception {
        when(callAssetService.listTransferResults(eq("call-1"))).thenReturn(List.of(
                com.callcenter.core.entity.TransferResult.builder()
                        .callId("call-1")
                        .attemptNo(1)
                        .transferStatus("success")
                        .build()
        ));

        mockMvc.perform(get("/api/call/transfer-result").param("callId", "call-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].attemptNo").value(1));
    }

    @Test
    void recording_query_returns_result() throws Exception {
        when(callAssetService.getRecording(eq("call-1"))).thenReturn(Optional.of(
                com.callcenter.core.entity.CallRecording.builder()
                        .callId("call-1")
                        .recordingPath("/tmp/call-1.wav")
                        .status("success")
                        .sourceType("freeswitch")
                        .build()
        ));

        mockMvc.perform(get("/api/call/recording").param("callId", "call-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recordingPath").value("/tmp/call-1.wav"));
    }

    @Test
    void summary_query_returns_result() throws Exception {
        when(callSummaryService.getSummary(eq("call-1"))).thenReturn(Optional.of(
                com.callcenter.core.entity.CallSummary.builder()
                        .callId("call-1")
                        .summaryText("summary")
                        .summaryStatus("success")
                        .build()
        ));

        mockMvc.perform(get("/api/call/summary").param("callId", "call-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.summaryText").value("summary"));
    }

    @Test
    void summary_generate_returns_result() throws Exception {
        when(callSummaryService.generateSummary(eq("call-1"), eq("hello"))).thenReturn(
                com.callcenter.core.entity.CallSummary.builder()
                        .callId("call-1")
                        .summaryText("summary")
                        .summaryStatus("success")
                        .build()
        );

        mockMvc.perform(post("/api/call/summary/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"callId":"call-1","transcript":"hello"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.summaryStatus").value("success"));
    }

    @Test
    void scenario_endpoints_return_results() throws Exception {
        when(callScenarioService.listEnabledScenarios()).thenReturn(List.of(
                new CallScenarioResponse(1L, "billing", "Billing", "Hello", 1, 1)
        ));
        when(callScenarioService.createScenario(org.mockito.ArgumentMatchers.any())).thenReturn(
                new CallScenarioResponse(2L, "support", "Support", "Hi", 1, 1)
        );

        mockMvc.perform(get("/api/call/scenario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].scenarioCode").value("billing"));

        mockMvc.perform(post("/api/call/scenario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scenarioCode":"support","scenarioName":"Support","welcomeText":"Hi"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.scenarioId").value(2));
    }

    @Test
    void ai_outbound_returns_result() throws Exception {
        when(aiOutboundService.startAiOutbound(org.mockito.ArgumentMatchers.any())).thenReturn(
                new AiOutboundCallResponse("call-9", 1L, "Billing", "Hello")
        );

        mockMvc.perform(post("/api/call/ai/outbound")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"caller":"1000","callee":"1001","scenarioId":1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.callId").value("call-9"));
    }

    @Test
    void recording_callback_returns_success_result() throws Exception {
        mockMvc.perform(post("/api/call/freeswitch/recording-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"callId":"call-123","recordingPath":"/tmp/call-123.wav","durationSec":18}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void transfer_callback_returns_bad_request_when_status_missing() throws Exception {
        mockMvc.perform(post("/api/call/freeswitch/transfer-callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"callId":"call-123","attemptNo":1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
