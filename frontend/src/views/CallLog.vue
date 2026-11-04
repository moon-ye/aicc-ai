<template>
  <section class="page">
    <div class="hero">
      <p class="eyebrow">T22</p>
      <h1>Call Logs</h1>
      <p>
        Query both raw and managed call logs to check the current call window,
        timing, direction, and hangup outcome.
      </p>
    </div>

    <div class="panel">
      <div class="panel-inner">
        <h2 class="panel-title">Log Query</h2>
        <p class="panel-subtitle">GET <code>/api/call/log</code> and <code>/api/call/managed-log</code></p>

        <el-form label-position="top" :model="filters" @submit.prevent>
          <el-row :gutter="16">
            <el-col :xs="24" :md="8">
              <el-form-item label="Phone">
                <el-input v-model="filters.phone" placeholder="1002 or 13800000000" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :md="8">
              <el-form-item label="Start Time">
                <el-date-picker
                  v-model="filters.startTime"
                  type="datetime"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  placeholder="2026-04-08 10:00:00"
                />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :md="8">
              <el-form-item label="End Time">
                <el-date-picker
                  v-model="filters.endTime"
                  type="datetime"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  placeholder="2026-04-08 11:00:00"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <div class="inline-actions">
            <el-button type="primary" :loading="rawLoading" @click="loadRawLogs">Query Raw Logs</el-button>
            <el-button :loading="managedLoading" @click="loadManagedLogs">Query Managed Logs</el-button>
          </div>
        </el-form>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="panel table-card">
        <div class="panel-inner">
          <h2 class="panel-title">Raw Logs</h2>
          <el-table :data="rawLogs" stripe>
            <el-table-column prop="callId" label="Call ID" min-width="180" />
            <el-table-column prop="direction" label="Direction" min-width="100" />
            <el-table-column prop="caller" label="Caller" min-width="120" />
            <el-table-column prop="callee" label="Callee" min-width="120" />
            <el-table-column prop="startTime" label="Start" min-width="180" />
            <el-table-column prop="endTime" label="End" min-width="180" />
            <el-table-column prop="durationSec" label="Duration" min-width="100" />
            <el-table-column prop="hangupCause" label="Hangup" min-width="140" />
          </el-table>
        </div>
      </div>

      <div class="panel table-card">
        <div class="panel-inner">
          <h2 class="panel-title">Managed Logs</h2>
          <el-table :data="managedLogs" stripe>
            <el-table-column prop="callId" label="Call ID" min-width="180" />
            <el-table-column prop="direction" label="Direction" min-width="100" />
            <el-table-column prop="caller" label="Caller" min-width="120" />
            <el-table-column prop="callee" label="Callee" min-width="120" />
            <el-table-column prop="startTime" label="Start" min-width="180" />
            <el-table-column prop="endTime" label="End" min-width="180" />
            <el-table-column prop="durationSec" label="Duration" min-width="100" />
            <el-table-column prop="hangupCause" label="Hangup" min-width="140" />
          </el-table>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { queryCallLogs, queryManagedLogs } from "../api/call.js";

const filters = reactive({
  phone: "",
  startTime: "",
  endTime: ""
});

const rawLogs = ref([]);
const managedLogs = ref([]);
const rawLoading = ref(false);
const managedLoading = ref(false);

async function loadRawLogs() {
  if (!filters.phone) {
    ElMessage.warning("Phone is required");
    return;
  }

  rawLoading.value = true;
  try {
    const result = await queryCallLogs(filters);
    if (result.code === 200) {
      rawLogs.value = result.data ?? [];
      ElMessage.success(`Loaded ${rawLogs.value.length} raw logs`);
      return;
    }
    ElMessage.error(result.msg || "Failed to query raw logs");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to query raw logs");
  } finally {
    rawLoading.value = false;
  }
}

async function loadManagedLogs() {
  if (!filters.phone) {
    ElMessage.warning("Phone is required");
    return;
  }

  managedLoading.value = true;
  try {
    const result = await queryManagedLogs(filters);
    if (result.code === 200) {
      managedLogs.value = result.data ?? [];
      ElMessage.success(`Loaded ${managedLogs.value.length} managed logs`);
      return;
    }
    ElMessage.error(result.msg || "Failed to query managed logs");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to query managed logs");
  } finally {
    managedLoading.value = false;
  }
}
</script>
