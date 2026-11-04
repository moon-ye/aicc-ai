package com.callcenter.core.service.impl;

import com.callcenter.core.entity.CallRecording;
import com.callcenter.core.entity.TransferResult;
import com.callcenter.core.event.CallCreatedEvent;
import com.callcenter.core.model.CallSession;
import com.callcenter.core.service.CallAssetService;
import com.callcenter.core.service.FreeSwitchCallbackService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FreeSwitchCallbackServiceImplTest {

    @Test
    void save_recording_marks_source_as_freeswitch() {
        CallAssetService callAssetService = mock(CallAssetService.class);
        CallSessionServiceImpl sessionService = new CallSessionServiceImpl();
        when(callAssetService.saveRecording(any())).thenAnswer(invocation -> invocation.getArgument(0));
        FreeSwitchCallbackService service = new FreeSwitchCallbackServiceImpl(callAssetService, sessionService);

        CallRecording result = service.saveRecording(
                "call-1",
                "/tmp/call-1.wav",
                null,
                "wav",
                12,
                null
        );

        assertThat(result.getCallId()).isEqualTo("call-1");
        assertThat(result.getStatus()).isEqualTo("success");
        assertThat(result.getSourceType()).isEqualTo("freeswitch");
    }

    @Test
    void save_transfer_result_updates_session_status() {
        CallAssetService callAssetService = mock(CallAssetService.class);
        CallSessionServiceImpl sessionService = new CallSessionServiceImpl();
        sessionService.rememberCallCreated(new CallCreatedEvent(
                "call-2",
                "1000",
                "1001",
                LocalDateTime.of(2026, 4, 8, 16, 0, 0),
                1
        ));
        when(callAssetService.saveTransferResult(any())).thenAnswer(invocation -> invocation.getArgument(0));
        FreeSwitchCallbackService service = new FreeSwitchCallbackServiceImpl(callAssetService, sessionService);

        TransferResult result = service.saveTransferResult(
                "call-2",
                1,
                7L,
                "1007",
                "success",
                null,
                null,
                LocalDateTime.of(2026, 4, 8, 16, 1, 0),
                LocalDateTime.of(2026, 4, 8, 16, 1, 5)
        );

        Optional<CallSession> session = sessionService.getSession("call-2");
        assertThat(result.getTransferStatus()).isEqualTo("success");
        assertThat(session).isPresent();
        assertThat(session.orElseThrow().getCurrentStatus()).isEqualTo(CallSession.STATUS_TRANSFERRED);
    }
}
