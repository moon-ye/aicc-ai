<template>
  <section class="page">
    <div class="hero">
      <p class="eyebrow">T22</p>
      <h1>Outbound Console</h1>
      <p>
        Trigger regular outbound calls and AI outbound calls from the same page.
        AI outbound can attach a configured scenario so the downstream flow can
        use welcome text and transfer policy.
      </p>
    </div>

    <div class="dashboard-grid">
      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Standard Outbound</h2>
          <p class="panel-subtitle">POST <code>/api/call/outbound</code></p>

          <el-form label-position="top" :model="outboundForm" @submit.prevent>
            <el-form-item label="Caller">
              <el-input v-model="outboundForm.caller" placeholder="1002" />
            </el-form-item>
            <el-form-item label="Callee">
              <el-input v-model="outboundForm.callee" placeholder="13800000000" />
            </el-form-item>
            <el-button type="primary" :loading="outboundSubmitting" @click="submitOutbound">
              Start Outbound
            </el-button>
          </el-form>

          <div v-if="outboundResult" class="result-box" style="margin-top: 20px">
            <p class="result-label">Created Call</p>
            <p class="result-value">{{ outboundResult.callId }}</p>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">AI Outbound</h2>
          <p class="panel-subtitle">POST <code>/api/call/ai/outbound</code></p>

          <el-form label-position="top" :model="aiForm" @submit.prevent>
            <el-form-item label="Caller">
              <el-input v-model="aiForm.caller" placeholder="1002" />
            </el-form-item>
            <el-form-item label="Callee">
              <el-input v-model="aiForm.callee" placeholder="13800000000" />
            </el-form-item>
            <el-form-item label="Scenario">
              <el-select v-model="aiForm.scenarioId" clearable placeholder="Select scenario">
                <el-option
                  v-for="scenario in scenarios"
                  :key="scenario.scenarioId"
                  :label="`${scenario.scenarioName} (${scenario.scenarioCode})`"
                  :value="scenario.scenarioId"
                />
              </el-select>
            </el-form-item>
            <el-button type="primary" :loading="aiSubmitting" @click="submitAiOutbound">
              Start AI Outbound
            </el-button>
          </el-form>

          <div v-if="aiResult" class="result-box" style="margin-top: 20px">
            <p class="result-label">AI Outbound Result</p>
            <p class="result-value">{{ aiResult.callId }}</p>
            <p class="result-meta">Scenario: {{ aiResult.scenarioName || "-" }}</p>
            <p class="result-meta">Welcome: {{ aiResult.welcomeText || "-" }}</p>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import {
  createAiOutboundCall,
  createOutboundCall,
  queryScenarios
} from "../api/call.js";

const outboundForm = reactive({
  caller: "",
  callee: ""
});

const aiForm = reactive({
  caller: "",
  callee: "",
  scenarioId: null
});

const outboundSubmitting = ref(false);
const aiSubmitting = ref(false);
const outboundResult = ref(null);
const aiResult = ref(null);
const scenarios = ref([]);

onMounted(loadScenarios);

async function loadScenarios() {
  try {
    const result = await queryScenarios();
    if (result.code === 200) {
      scenarios.value = result.data ?? [];
    }
  } catch {
    scenarios.value = [];
  }
}

async function submitOutbound() {
  if (!outboundForm.caller || !outboundForm.callee) {
    ElMessage.warning("Caller and callee are required");
    return;
  }

  outboundSubmitting.value = true;
  try {
    const result = await createOutboundCall(outboundForm);
    if (result.code === 200) {
      outboundResult.value = result.data;
      ElMessage.success("Outbound call created");
      return;
    }
    ElMessage.error(result.msg || "Failed to create outbound call");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to create outbound call");
  } finally {
    outboundSubmitting.value = false;
  }
}

async function submitAiOutbound() {
  if (!aiForm.caller || !aiForm.callee) {
    ElMessage.warning("Caller and callee are required");
    return;
  }

  aiSubmitting.value = true;
  try {
    const payload = {
      caller: aiForm.caller,
      callee: aiForm.callee,
      scenarioId: aiForm.scenarioId
    };
    const result = await createAiOutboundCall(payload);
    if (result.code === 200) {
      aiResult.value = result.data;
      ElMessage.success("AI outbound call created");
      return;
    }
    ElMessage.error(result.msg || "Failed to create AI outbound call");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to create AI outbound call");
  } finally {
    aiSubmitting.value = false;
  }
}
</script>
