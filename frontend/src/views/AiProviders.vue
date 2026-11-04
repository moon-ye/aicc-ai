<template>
  <section class="page">
    <div class="hero">
      <p class="eyebrow">T22 / T25</p>
      <h1>AI Provider Status</h1>
      <p>
        Inspect the active ASR, TTS, and LLM providers selected by the backend
        wrapper layer, including whether each provider is running in mock mode.
      </p>
    </div>

    <div class="panel">
      <div class="panel-inner">
        <h2 class="panel-title">Provider Snapshot</h2>
        <p class="panel-subtitle">GET <code>/api/call/ai/provider-status</code></p>
        <el-button :loading="loading" @click="loadStatus">Refresh Status</el-button>
      </div>
    </div>

    <div class="dashboard-grid" v-if="status">
      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">ASR</h2>
          <div class="result-box">
            <p class="result-label">Provider</p>
            <p class="result-value">{{ status.asrProvider }}</p>
            <p class="result-meta">Mock: {{ status.asrMock ? "yes" : "no" }}</p>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">TTS</h2>
          <div class="result-box">
            <p class="result-label">Provider</p>
            <p class="result-value">{{ status.ttsProvider }}</p>
            <p class="result-meta">Mock: {{ status.ttsMock ? "yes" : "no" }}</p>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">LLM</h2>
          <div class="result-box">
            <p class="result-label">Provider</p>
            <p class="result-value">{{ status.llmProvider }}</p>
            <p class="result-meta">Mock: {{ status.llmMock ? "yes" : "no" }}</p>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { queryAiProviderStatus } from "../api/call.js";

const loading = ref(false);
const status = ref(null);

onMounted(loadStatus);

async function loadStatus() {
  loading.value = true;
  try {
    const result = await queryAiProviderStatus();
    if (result.code === 200) {
      status.value = result.data;
      return;
    }
    ElMessage.error(result.msg || "Failed to query provider status");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to query provider status");
  } finally {
    loading.value = false;
  }
}
</script>
