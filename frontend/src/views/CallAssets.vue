<template>
  <section class="page">
    <div class="hero">
      <p class="eyebrow">T23 / T25</p>
      <h1>Call Assets</h1>
      <p>
        Inspect recording metadata, existing summaries, and trigger summary
        generation from transcript text for a selected call.
      </p>
    </div>

    <div class="dashboard-grid">
      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Recording Query</h2>
          <p class="panel-subtitle">GET <code>/api/call/recording</code></p>

          <el-form label-position="top" :model="recordingForm" @submit.prevent>
            <el-form-item label="Call ID">
              <el-input v-model="recordingForm.callId" placeholder="call-20260408-001" />
            </el-form-item>
            <el-button type="primary" :loading="recordingLoading" @click="loadRecording">
              Query Recording
            </el-button>
          </el-form>

          <div v-if="recordingResult" class="result-box" style="margin-top: 20px">
            <p class="result-label">Recording Metadata</p>
            <p class="result-value">{{ recordingResult.recordingPath || "-" }}</p>
            <p class="result-meta">Resource: {{ recordingResult.resourceId || "-" }}</p>
            <p class="result-meta">Format: {{ recordingResult.format || "-" }}</p>
            <p class="result-meta">Duration: {{ recordingResult.durationSec ?? "-" }}</p>
            <p class="result-meta">Status: {{ recordingResult.status || "-" }}</p>
            <p class="result-meta">Source: {{ recordingResult.sourceType || "-" }}</p>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Summary Query</h2>
          <p class="panel-subtitle">GET <code>/api/call/summary</code></p>

          <el-form label-position="top" :model="summaryQueryForm" @submit.prevent>
            <el-form-item label="Call ID">
              <el-input v-model="summaryQueryForm.callId" placeholder="call-20260408-001" />
            </el-form-item>
            <el-button :loading="summaryLoading" @click="loadSummary">
              Query Summary
            </el-button>
          </el-form>

          <div v-if="summaryResult" class="result-box" style="margin-top: 20px">
            <p class="result-label">Summary Result</p>
            <p class="result-value">{{ summaryResult.summaryStatus || "-" }}</p>
            <p class="result-meta">Result Code: {{ summaryResult.resultCode || "-" }}</p>
            <p class="result-meta">Tags: {{ summaryResult.tags || "-" }}</p>
            <p class="result-meta">Source: {{ summaryResult.sourceType || "-" }}</p>
            <p class="result-meta">{{ summaryResult.summaryText || "-" }}</p>
          </div>
        </div>
      </div>
    </div>

    <div class="panel">
      <div class="panel-inner">
        <h2 class="panel-title">Generate Summary</h2>
        <p class="panel-subtitle">POST <code>/api/call/summary/generate</code></p>

        <el-form label-position="top" :model="generateForm" @submit.prevent>
          <el-form-item label="Call ID">
            <el-input v-model="generateForm.callId" placeholder="call-20260408-001" />
          </el-form-item>
          <el-form-item label="Transcript">
            <el-input
              v-model="generateForm.transcript"
              type="textarea"
              :rows="6"
              placeholder="Paste ASR transcript or manual conversation text"
            />
          </el-form-item>
          <el-button type="primary" :loading="generating" @click="submitGenerateSummary">
            Generate Summary
          </el-button>
        </el-form>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { generateSummary, queryRecording, querySummary } from "../api/call.js";

const recordingForm = reactive({
  callId: ""
});

const summaryQueryForm = reactive({
  callId: ""
});

const generateForm = reactive({
  callId: "",
  transcript: ""
});

const recordingLoading = ref(false);
const summaryLoading = ref(false);
const generating = ref(false);
const recordingResult = ref(null);
const summaryResult = ref(null);

async function loadRecording() {
  if (!recordingForm.callId) {
    ElMessage.warning("Call ID is required");
    return;
  }

  recordingLoading.value = true;
  try {
    const result = await queryRecording(recordingForm.callId);
    if (result.code === 200) {
      recordingResult.value = result.data;
      ElMessage.success(result.data ? "Recording loaded" : "No recording found");
      return;
    }
    ElMessage.error(result.msg || "Failed to query recording");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to query recording");
  } finally {
    recordingLoading.value = false;
  }
}

async function loadSummary() {
  if (!summaryQueryForm.callId) {
    ElMessage.warning("Call ID is required");
    return;
  }

  summaryLoading.value = true;
  try {
    const result = await querySummary(summaryQueryForm.callId);
    if (result.code === 200) {
      summaryResult.value = result.data;
      ElMessage.success(result.data ? "Summary loaded" : "No summary found");
      return;
    }
    ElMessage.error(result.msg || "Failed to query summary");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to query summary");
  } finally {
    summaryLoading.value = false;
  }
}

async function submitGenerateSummary() {
  if (!generateForm.callId) {
    ElMessage.warning("Call ID is required");
    return;
  }

  generating.value = true;
  try {
    const result = await generateSummary(generateForm);
    if (result.code === 200) {
      summaryResult.value = result.data;
      summaryQueryForm.callId = generateForm.callId;
      ElMessage.success("Summary generated");
      return;
    }
    ElMessage.error(result.msg || "Failed to generate summary");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to generate summary");
  } finally {
    generating.value = false;
  }
}
</script>
