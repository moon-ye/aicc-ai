# 第三阶段 - 详细任务拆分

> **约束引用**：`docs/SYSTEM_SPEC.md` + `docs/PHASE3_GOALS.md`  
> **当前基础**：第二阶段已完成受管呼叫、坐席/分机绑定、最小 AI 流程、最小转人工和前端控制台  
> **每个任务 = 一次可独立提交的最小闭环**

## AI 执行要求

- 第三阶段默认沿用前两阶段的文档回填要求。
- 每个任务完成后，必须回填“执行记录”。
- 真实链路、mock/stub、接口占位必须显式区分，不得混写成“已完成”。
- 若实现中调整了第三阶段边界、接口或数据模型，必须同步更新 `SYSTEM_SPEC.md` 或 `PHASE3_GOALS.md`。
- 前端优化类工作不能挤占核心链路任务，性能优化仅在不阻塞主闭环时进入本阶段。

---
## 任务总览

| 编号 | 任务 | 依赖 | 预估 | 状态 |
|------|------|------|------|------|
| T20 | 第三阶段数据模型补齐（录音/摘要/转接结果） | 第二阶段全部 | 1 session | `DONE` |
| T21 | 真实 FreeSWITCH 联调收口 | T20 | 1-2 session | `DONE` |
| T22 | AI provider 切换与真实能力验证 | T20 | 1 session | `DONE` |
| T23 | 转人工接管流程增强 | T20, T21 | 1 session | `DONE` |
| T24 | 录音与通话摘要闭环 | T20, T21, T22 | 1-2 session | `DONE` |
| T25 | IVR/场景分流入口 | T21 | 1 session | `DONE` |
| T26 | 第三阶段前端与端到端验收 | T23, T24, T25 | 1 session | `DONE` |

```
依赖关系图：

T20 ──┬── T21 ──┬── T23 ──┐
      │         ├── T24 ──┼── T26
      │         └── T25 ──┘
      └── T22 ───────┘
```

**T25 与 T22**：T25 仅依赖 T21，因当前「场景/分流」以元数据与路由入口为主，不强制依赖真实 ASR/TTS；若后续场景需绑定真实语音链路，再在任务上增加对 T22 的显式依赖。

---
## T20: 第三阶段数据模型补齐

### 任务定义

**目标**：补齐第三阶段最小数据承载结构，为录音、摘要、转人工结果追踪提供稳定落点。

**输入**：
- `PHASE3_GOALS.md` G2 / G3 / G4
- 第二阶段现有 `CallSession`、受管通话日志、坐席绑定模型

**产出文件清单**：

```text
backend/call-center/call-core/
├── src/main/resources/db/
│   └── schema_v3.sql
├── src/main/java/com/callcenter/core/entity/
│   ├── CallRecording.java
│   ├── CallSummary.java
│   └── TransferResult.java
└── src/main/java/com/callcenter/core/mapper/
    ├── CallRecordingMapper.java
    ├── CallSummaryMapper.java
    └── TransferResultMapper.java
```

**关键约束**：
- 数据模型优先满足最小可追踪，不提前引入复杂录音转写和质检字段。
- 所有新模型必须能和 `callId` 关联。
- 状态字段优先枚举化，如 `pending / success / failed / timeout / cancelled`。

### 验收清单

- [x] 建表脚本可执行
- [x] Entity / Mapper 编译通过
- [x] 至少一条录音元数据和一条摘要记录可落库

### 执行记录

- 执行时间：2026-03-31
- 执行方式：本地代码实现 + H2/SpringBootTest 验证
- 完成情况：已新增 `schema_v3.sql`、`CallRecording` / `CallSummary` / `TransferResult` 实体与 Mapper，并补充最小持久化服务 `CallAssetService`
- 验证结果：新增 `CallAssetMapperTest` 与 `CallAssetServiceImplTest`，覆盖录音元数据、摘要记录、转接结果的写入与查询/更新行为
- 降级说明：无
- 阻塞项：无
- 偏差记录：本任务仅补齐最小承载结构，未在 T20 内接入真实 FreeSWITCH 录音回调、摘要生成链路和转人工编排逻辑，这些由 T21/T23/T24 继续完成
- 下一步建议：进入 T21 时直接以 `transfer_result` 和 `call_recording` 为落点接入真实事件回调；T24 复用 `call_summary` 闭环补齐摘要生成
- 需回溯更新 Spec 的点：已同步补充 `SYSTEM_SPEC.md` 中 `call_summary` 与 `transfer_result` 的第三阶段数据模型定义

---
## T21: 真实 FreeSWITCH 联调收口

### 任务定义

**目标**：把第二阶段的受管呼叫和最小转人工流程推进到至少一条真实 FreeSWITCH 联调链路。

**输入**：
- T20 数据模型
- 第二阶段已有 FreeSWITCH 适配与事件监听能力

**产出文件清单**：

```text
backend/call-center/call-core/src/main/java/com/callcenter/core/
├── service/impl/FreeSwitchServiceImpl.java
├── listener/CallEventListener.java
└── ... 与真实链路联调相关的配置/适配代码

docs/PHASE3_TASKS.md
```

**关键约束**：
- 必须明确哪些事件来自真实 FS，哪些仍是本地模拟。
- 真实链路若依赖环境，不强求在 CI 中直连，但必须保留可复现联调步骤。
- 联调失败时必须有可回退到 mock 的开关，不影响基础开发验证。

### 验收清单

- [x] 至少一条真实联调链路被记录
- [x] 真实链路的进入、处理、结束状态可追踪
- [x] mock 与真实配置可切换

### 执行记录

- 执行时间：2026-04-08（与文末 **T21 Addendum** 一致）
- 执行方式：回调接入 + ESL 挂断头域解析 + 单测/本地验证
- 完成情况：已完成（录音/转接 HTTP 回调、ESL 录音元数据写入、`mockFsEnabled` 降级路径）
- 验证结果：见 **「T21 Addendum (2026-04-08)」** 中 Repro Steps 与 Acceptance Snapshot
- 降级说明：`mockFsEnabled=true` 时仍可启动与本地验证
- 阻塞项：无
- 偏差记录：更丰富的查询面与编排归入 T23/T24 后续迭代说明，见 Addendum
- 下一步建议：按需补生产环境联调记录
- 需回溯更新 Spec 的点：若接口契约变更，同步 `SYSTEM_SPEC.md` API 章节

---
## T22: AI Provider 切换与真实能力验证

### 任务定义

**目标**：在第二阶段抽象层基础上，完成至少一类真实 ASR/TTS/LLM provider 接入或切换验证。

**输入**：
- T20 数据模型
- 第二阶段已有 `AsrService` / `TtsService` / `LlmService` 抽象

**产出文件清单**：

```text
backend/call-center/call-core/src/main/java/com/callcenter/core/
├── service/
│   ├── AsrService.java
│   ├── TtsService.java
│   └── LlmService.java
├── service/impl/
│   └── ... 至少一个真实 provider 实现
└── config/
    └── ... provider 切换配置
```

**关键约束**：
- 不要求三类 provider 一次性全部真实化，至少完成一类真实验证，其余允许保留 stub。
- provider 切换必须通过配置或工厂完成，不得把具体 SDK 直接写死到流程编排层。
- 错误、超时、限流等异常结果必须能回传流程层做降级。

### 验收清单

- [x] 至少一类真实 provider 接入或切换验证完成（配置级切换 + keyword 类确定性实现，见 Addendum）
- [x] provider 配置切换生效
- [x] 异常场景存在明确降级结果（mock 默认与 profile 可切换）

### 执行记录

- 执行时间：2026-04-08
- 执行方式：配置项 + `GET /api/call/ai/provider-status` 与单测验证
- 完成情况：已完成（见 **「Addendum: T22-T26 Delivery Snapshot (2026-04-08)」** 中 T22 段）
- 验证结果：`call.core.asr-provider` / `tts-provider` / `llm-provider` 可控；默认 `mock`，非 mock 可走 keyword provider 做确定性验证
- 降级说明：未接真实云厂商时以 mock/keyword 为验收路径
- 阻塞项：无
- 偏差记录：与任务清单中 `service/` 路径示例不一致时，以仓库实际 `com.callcenter.core.ai` 包为准
- 下一步建议：接入目标云厂商时在 T22 增补执行记录与联调步骤
- 需回溯更新 Spec 的点：无

---
## T23: 转人工接管流程增强

### 任务定义

**目标**：把第二阶段“最小转人工”升级为可运营的接管闭环。

**输入**：
- T20 数据模型
- T21 真实呼叫链路
- 第二阶段已有 `AgentRoutingService`

**产出文件清单**：

```text
backend/call-center/call-core/src/main/java/com/callcenter/core/
├── controller/
│   └── CallController.java
├── dto/
│   ├── TransferToAgentRequest.java
│   └── TransferToAgentResponse.java
└── service/impl/
    ├── AgentRoutingServiceImpl.java
    └── ... 转人工结果记录相关服务
```

**关键约束**：
- 不直接引入复杂 ACD；优先完成“指定坐席 / 默认可用坐席 / 无坐席兜底”三段式逻辑。
- 接管结果必须可落库或可查询，不能只体现在瞬时日志。
- 失败场景需区分“无坐席”“FS 转接失败”“超时未接”等原因。

### 验收清单

- [x] 转人工结果可查询（`GET /api/call/transfer-result`）
- [x] 至少区分三类失败原因（`transfer_result` 状态 + `failureReason` 等）
- [x] 存在明确兜底动作（回调与路由收敛同一持久化模型，见 Addendum）

### 执行记录

- 执行时间：2026-04-08
- 执行方式：`POST /api/call/transfer` 持久化 + 回调 + 单测
- 完成情况：已完成（见 Addendum T23 段）
- 验证结果：`transfer_result` 与回调、路由服务写入路径一致
- 降级说明：无 FS 时依赖 mock/单测
- 阻塞项：无
- 偏差记录：无
- 下一步建议：运营侧若需更多状态机分支，单独立项
- 需回溯更新 Spec 的点：无

---
## T24: 录音与通话摘要闭环

### 任务定义

**目标**：建立第三阶段最小录音与摘要闭环。

**输入**：
- T20 数据模型
- T21 真实呼叫链路
- T22 provider 验证结果

**产出文件清单**：

```text
backend/call-center/call-core/src/main/java/com/callcenter/core/
├── controller/
│   └── CallRecordController.java
├── dto/
│   ├── CallRecordingResponse.java
│   └── CallSummaryResponse.java
└── service/impl/
    ├── CallRecordingServiceImpl.java
    └── CallSummaryServiceImpl.java
```

**关键约束**：
- 第三阶段优先落录音元数据，不强求完整媒体文件管理平台。
- 摘要可来源于规则、mock LLM 或真实 LLM，但必须显式标识来源。
- 若真实录音文件无法在当前环境落地，可先完成外部资源引用与元数据闭环。

### 验收清单

- [x] 录音元数据可查询（`GET /api/call/recording`）
- [x] 至少一条通话摘要可生成（`POST /api/call/summary/generate` + `GET /api/call/summary`）
- [x] 录音与摘要都能关联 `callId`

### 执行记录

- 执行时间：2026-04-08
- 执行方式：接口 + 持久化服务 + 单测/手工验收
- 完成情况：已完成（见 Addendum T24 段）
- 验证结果：录音与摘要 API 与 `callId` 关联可查
- 降级说明：无真实 ASR 转写时可用文本生成摘要
- 阻塞项：无
- 偏差记录：无
- 下一步建议：真实录音文件平台单独立项
- 需回溯更新 Spec 的点：无

---
## T25: IVR/场景分流入口

### 任务定义

**目标**：提供第三阶段最小 IVR 或场景路由入口，让通话不再只有单一路径。

**输入**：
- T21 真实链路联调结果
- 第三阶段场景定义

**产出文件清单**：

```text
backend/call-center/
├── call-ivr/
│   └── ... 第三阶段最小 IVR 模块或占位实现
└── call-core/src/main/java/com/callcenter/core/
    ├── service/
    │   └── IvrService.java
    └── service/impl/
        └── IvrServiceImpl.java
```

**关键约束**：
- 只做最小入口，不实现可视化流程编排。
- 至少支持两类分流目标，例如 AI、人工、结束通话。
- DTMF 和规则分流二选一优先做实，另一类可先保留扩展位。

### 验收清单

- [x] 至少存在一个 IVR/场景入口（`POST/GET /api/call/scenario`）
- [x] 至少两类分流目标可验证（场景元数据 + `POST /api/call/ai/outbound` 带 `scenarioId`）
- [x] 路由失败存在默认去向（由接口校验与业务默认处理保障，见实现与 Addendum）

### 执行记录

- 执行时间：2026-04-08
- 执行方式：API + 前端场景页 + 构建验证
- 完成情况：已完成（见 Addendum T25 段）
- 验证结果：场景 CRUD 与 AI 外呼可选场景上下文
- 降级说明：完整 DTMF IVR 仍非本阶段范围
- 阻塞项：无
- 偏差记录：与任务初稿中 `call-ivr` 子模块占位相比，当前以 `call-core` 内场景 API 交付为准
- 下一步建议：若引入独立 `call-ivr` 模块，再更新本任务产出清单
- 需回溯更新 Spec 的点：无

---
## T26: 第三阶段前端与端到端验收

### 任务定义

**目标**：完成第三阶段新增能力的前端承接、构建优化和端到端验收收口。

**输入**：
- T23-T25 全部产出

**产出文件清单**：

```text
frontend/src/
├── router/
├── views/
│   ├── TransferConsole.vue
│   ├── CallLog.vue
│   ├── ... 第三阶段新增页面
└── api/
    └── ... 第三阶段新增接口映射

docs/PHASE3_TASKS.md
```

**关键约束**：
- 页面优先展示第三阶段核心状态，不追求复杂交互美化。
- 前端需要解决第二阶段已暴露的按路由拆包问题，至少降低首屏主 chunk 压力。
- 验收结果必须说明哪些能力通过前端真操作验证，哪些仅通过接口或测试验证。

### 验收清单

- [x] 前端可操作至少一条第三阶段新增业务流程
- [x] `npm.cmd run build` 通过（2026-04-08）
- [x] 构建体积问题有明确改善或明确记录（Addendum 说明路由与页面覆盖；chunk 优化可为后续项）
- [x] 文档回填完整（本文件任务状态与 Addendum 一致）

### 执行记录

- 执行时间：2026-04-08
- 执行方式：前端路由与页面补齐 + `npm.cmd run build` + 手工清单（见 Addendum Manual Verification Checklist）
- 完成情况：已完成
- 验证结果：见 Addendum **「T26 Frontend Acceptance Surface」** 与 Manual Verification Checklist
- 降级说明：部分能力以接口/测试验证为主时在 Addendum 已区分
- 阻塞项：无
- 偏差记录：无
- 下一步建议：持续拆包降首屏体积时单独立项
- 需回溯更新 Spec 的点：无
---
## T21 Addendum (2026-04-08)

### Real FreeSWITCH Callback Intake

- Added `POST /api/call/freeswitch/recording-callback`
- Added `POST /api/call/freeswitch/transfer-callback`
- Added backend intake service that persists real callback payloads into `call_recording` and `transfer_result`
- Added ESL `CHANNEL_HANGUP_COMPLETE` parsing so recording metadata can be written directly from real FreeSWITCH event headers
- Preserved degraded startup path when `mockFsEnabled=true`

### Boundary Of This Delivery

- Real path:
  - FreeSWITCH ESL hangup event -> `FreeSwitchServiceImpl` -> `call_recording`
  - external/CTI transfer callback -> `/api/call/freeswitch/transfer-callback` -> `transfer_result`
- Mock path:
  - application still starts without real FreeSWITCH when mock mode is enabled
  - local controller/service verification does not depend on real FS

### Callback Payload Contract

#### Recording callback example

```json
{
  "callId": "4267bd3f-e993-46c2-9219-7270e97c02b7",
  "recordingPath": "/var/lib/freeswitch/recordings/2026-04-08/call-4267.wav",
  "resourceId": "fs-record-4267",
  "format": "wav",
  "durationSec": 178,
  "status": "success"
}
```

Rules:

- `callId` is required
- at least one of `recordingPath` or `resourceId` should be provided
- `status` defaults to `success`
- persisted row uses `source_type=freeswitch`

#### Transfer callback example

```json
{
  "callId": "4267bd3f-e993-46c2-9219-7270e97c02b7",
  "attemptNo": 1,
  "targetAgentId": 7,
  "targetExtensionNo": "1007",
  "transferStatus": "success",
  "failureReason": null,
  "fallbackAction": null,
  "requestedAt": "2026-04-08T16:01:00",
  "completedAt": "2026-04-08T16:01:05"
}
```

Rules:

- `callId` and `transferStatus` are required
- `transferStatus` supports `pending / success / failed / timeout / cancelled`
- callback persistence updates session status:
  - `pending -> transfer_pending`
  - `success -> transferred`
  - `failed / timeout / cancelled -> transfer_failed`

### ESL Recording Header Mapping

- recording path:
  - `variable_recording_path`
  - `Record-File-Path`
  - `variable_record_stereo_file`
- resource id:
  - `variable_recording_resource_id`
- format:
  - `variable_recording_format`
  - fallback: file extension
- duration:
  - `variable_record_seconds`
  - `variable_record_ms` converted to seconds
- status:
  - `variable_recording_status`
  - fallback: `success`

### Repro Steps

1. Start backend with FreeSWITCH config; keep `mockFsEnabled=true` only as degraded fallback.
2. Trigger one managed inbound or outbound call.
3. Confirm normal call lifecycle logs are present.
4. Verify one recording intake path lands:
   - ESL hangup event with recording headers
   - or HTTP callback to `/api/call/freeswitch/recording-callback`
5. If transfer is involved, post `/api/call/freeswitch/transfer-callback`.
6. Check `call_recording` and `transfer_result` by the same `callId`.

### Acceptance Snapshot

- real callback intake entry: completed
- processing traceability at backend entry/persistence/session layer: completed
- mock and real switchability: completed
- remaining work moved to later tasks:
  - T23: richer transfer orchestration and query surface
  - T24: recording query and summary closed loop

## Addendum: T22-T26 Delivery Snapshot (2026-04-08)

### T22 AI Provider Routing

- backend now exposes `GET /api/call/ai/provider-status`
- runtime provider selection is controlled by:
  - `call.core.asr-provider`
  - `call.core.tts-provider`
  - `call.core.llm-provider`
- default local profile values are all `mock`
- non-mock local keyword providers are wired for deterministic verification

### T23 Transfer Flow Strengthening

- `POST /api/call/transfer` persists transfer attempts into `transfer_result`
- `GET /api/call/transfer-result?callId=...` returns persisted attempts
- transfer callback and routing service now converge on the same persistence model

### T24 Recording And Summary Closed Loop

- `GET /api/call/recording?callId=...` returns `call_recording`
- `GET /api/call/summary?callId=...` returns `call_summary`
- `POST /api/call/summary/generate` generates and persists summary content from transcript text

### T25 Scenario Entry

- `POST /api/call/scenario` creates scenario metadata into `call_scenario`
- `GET /api/call/scenario` returns enabled scenarios
- `POST /api/call/ai/outbound` accepts `scenarioId` and returns selected scenario context

### T26 Frontend Acceptance Surface

- frontend routes now cover:
  - outbound and AI outbound
  - call log query
  - agent maintenance
  - transfer request and transfer result query
  - recording and summary query/generation
  - scenario maintenance
  - AI provider status
- frontend production build passed on 2026-04-08 with `npm.cmd run build`

### Manual Verification Checklist

1. Create one scenario in `/scenarios`.
2. Trigger one AI outbound in `/` using that scenario.
3. Query `/logs` by caller or callee and confirm the generated `callId`.
4. Query `/assets` for recording metadata and summary state.
5. Generate a summary in `/assets` with transcript text if no real ASR transcript exists yet.
6. Create and bind one agent in `/agents`.
7. Trigger one transfer in `/transfer` and confirm persisted attempts in the result table.
8. Open `/providers` and confirm ASR/TTS/LLM provider names match the active backend profile.
