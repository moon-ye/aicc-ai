<template>
  <section class="page">
    <div class="hero">
      <p class="eyebrow">T24</p>
      <h1>Transfer Console</h1>
      <p>
        Submit a transfer request and inspect the persisted transfer result
        attempts for a given call.
      </p>
    </div>

    <div class="dashboard-grid">
      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Transfer Request</h2>
          <p class="panel-subtitle">POST <code>/api/call/transfer</code></p>

          <el-form label-position="top" :model="transferForm" @submit.prevent>
            <el-form-item label="Call ID">
              <el-input v-model="transferForm.callId" placeholder="call-20260408-001" />
            </el-form-item>
            <el-form-item label="Target Agent ID">
              <el-input v-model="transferForm.targetAgentId" placeholder="1" />
            </el-form-item>
            <el-button type="primary" :loading="submitting" @click="submitTransfer">
              Submit Transfer
            </el-button>
          </el-form>

          <div v-if="transferResult" class="result-box" style="margin-top: 20px">
            <p class="result-label">Latest Transfer</p>
            <p class="result-value">{{ transferResult.callId }}</p>
            <p class="result-meta">Agent: {{ transferResult.agentId ?? "-" }}</p>
            <p class="result-meta">Extension: {{ transferResult.extensionNo ?? "-" }}</p>
            <p class="result-meta">Status: {{ transferResult.status ?? "-" }}</p>
            <p class="result-meta">Success: {{ transferResult.success ? "yes" : "no" }}</p>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Transfer Result Query</h2>
          <p class="panel-subtitle">GET <code>/api/call/transfer-result</code></p>

          <el-form label-position="top" :model="queryForm" @submit.prevent>
            <el-form-item label="Call ID">
              <el-input v-model="queryForm.callId" placeholder="call-20260408-001" />
            </el-form-item>
            <el-button :loading="querying" @click="loadTransferResults">
              Query Results
            </el-button>
          </el-form>
        </div>
      </div>
    </div>

    <div class="panel table-card">
      <div class="panel-inner">
        <h2 class="panel-title">Persisted Attempts</h2>
        <el-table :data="transferRows" stripe>
          <el-table-column prop="callId" label="Call ID" min-width="180" />
          <el-table-column prop="attemptNo" label="Attempt" min-width="90" />
          <el-table-column prop="targetAgentId" label="Agent ID" min-width="100" />
          <el-table-column prop="targetExtensionNo" label="Extension" min-width="120" />
          <el-table-column prop="transferStatus" label="Status" min-width="140" />
          <el-table-column prop="failureReason" label="Failure Reason" min-width="180" />
          <el-table-column prop="fallbackAction" label="Fallback" min-width="140" />
          <el-table-column prop="requestedAt" label="Requested At" min-width="180" />
          <el-table-column prop="completedAt" label="Completed At" min-width="180" />
        </el-table>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { queryTransferResults, transferCall } from "../api/call.js";

const transferForm = reactive({
  callId: "",
  targetAgentId: ""
});

const queryForm = reactive({
  callId: ""
});

const submitting = ref(false);
const querying = ref(false);
const transferResult = ref(null);
const transferRows = ref([]);

async function submitTransfer() {
  if (!transferForm.callId) {
    ElMessage.warning("Call ID is required");
    return;
  }

  submitting.value = true;
  try {
    const payload = {
      callId: transferForm.callId,
      targetAgentId: transferForm.targetAgentId ? Number(transferForm.targetAgentId) : null
    };
    const result = await transferCall(payload);
    if (result.code === 200) {
      transferResult.value = result.data;
      queryForm.callId = transferForm.callId;
      ElMessage.success("Transfer request submitted");
      return;
    }
    ElMessage.error(result.msg || "Failed to submit transfer");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to submit transfer");
  } finally {
    submitting.value = false;
  }
}

async function loadTransferResults() {
  if (!queryForm.callId) {
    ElMessage.warning("Call ID is required");
    return;
  }

  querying.value = true;
  try {
    const result = await queryTransferResults(queryForm.callId);
    if (result.code === 200) {
      transferRows.value = result.data ?? [];
      ElMessage.success(`Loaded ${transferRows.value.length} transfer attempts`);
      return;
    }
    ElMessage.error(result.msg || "Failed to query transfer results");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to query transfer results");
  } finally {
    querying.value = false;
  }
}
</script>
