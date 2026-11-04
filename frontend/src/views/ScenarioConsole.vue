<template>
  <section class="page">
    <div class="hero">
      <p class="eyebrow">T26</p>
      <h1>Scenario Console</h1>
      <p>
        Create AI outbound scenarios and inspect the enabled scenario catalog
        used by the AI outbound entrypoint.
      </p>
    </div>

    <div class="dashboard-grid">
      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Create Scenario</h2>
          <p class="panel-subtitle">POST <code>/api/call/scenario</code></p>

          <el-form label-position="top" :model="createForm" @submit.prevent>
            <el-form-item label="Scenario Code">
              <el-input v-model="createForm.scenarioCode" placeholder="loan_reminder" />
            </el-form-item>
            <el-form-item label="Scenario Name">
              <el-input v-model="createForm.scenarioName" placeholder="Loan Reminder" />
            </el-form-item>
            <el-form-item label="Welcome Text">
              <el-input
                v-model="createForm.welcomeText"
                type="textarea"
                :rows="4"
                placeholder="Hello, this is the service bot..."
              />
            </el-form-item>
            <el-form-item label="Transfer Enabled">
              <el-switch v-model="createForm.transferEnabled" />
            </el-form-item>
            <el-form-item label="Enabled">
              <el-switch v-model="createForm.enabled" />
            </el-form-item>
            <el-button type="primary" :loading="creating" @click="submitCreateScenario">
              Create Scenario
            </el-button>
          </el-form>
        </div>
      </div>

      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Active Scenarios</h2>
          <p class="panel-subtitle">GET <code>/api/call/scenario</code></p>
          <el-button :loading="loading" @click="loadScenarios">Refresh Scenarios</el-button>
        </div>
      </div>
    </div>

    <div class="panel table-card">
      <div class="panel-inner">
        <h2 class="panel-title">Scenario List</h2>
        <el-table :data="scenarios" stripe>
          <el-table-column prop="scenarioId" label="ID" min-width="80" />
          <el-table-column prop="scenarioCode" label="Code" min-width="160" />
          <el-table-column prop="scenarioName" label="Name" min-width="160" />
          <el-table-column prop="welcomeText" label="Welcome Text" min-width="260" />
          <el-table-column prop="transferEnabled" label="Transfer" min-width="100" />
          <el-table-column prop="enabled" label="Enabled" min-width="100" />
        </el-table>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { createScenario, queryScenarios } from "../api/call.js";

const createForm = reactive({
  scenarioCode: "",
  scenarioName: "",
  welcomeText: "",
  transferEnabled: true,
  enabled: true
});

const creating = ref(false);
const loading = ref(false);
const scenarios = ref([]);

onMounted(loadScenarios);

async function loadScenarios() {
  loading.value = true;
  try {
    const result = await queryScenarios();
    if (result.code === 200) {
      scenarios.value = result.data ?? [];
      return;
    }
    ElMessage.error(result.msg || "Failed to query scenarios");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to query scenarios");
  } finally {
    loading.value = false;
  }
}

async function submitCreateScenario() {
  if (!createForm.scenarioCode || !createForm.scenarioName) {
    ElMessage.warning("Scenario code and name are required");
    return;
  }

  creating.value = true;
  try {
    const payload = {
      scenarioCode: createForm.scenarioCode,
      scenarioName: createForm.scenarioName,
      welcomeText: createForm.welcomeText,
      transferEnabled: createForm.transferEnabled ? 1 : 0,
      enabled: createForm.enabled ? 1 : 0
    };
    const result = await createScenario(payload);
    if (result.code === 200) {
      ElMessage.success("Scenario created");
      await loadScenarios();
      return;
    }
    ElMessage.error(result.msg || "Failed to create scenario");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to create scenario");
  } finally {
    creating.value = false;
  }
}
</script>
