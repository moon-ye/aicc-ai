<template>
  <section class="page">
    <div class="hero">
      <p class="eyebrow">Agents</p>
      <h1>Agent Console</h1>
      <p>
        Maintain agents and extension bindings so transfer routing has real
        targets to work with during manual verification.
      </p>
    </div>

    <div class="dashboard-grid">
      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Create Agent</h2>
          <el-form label-position="top" :model="createForm" @submit.prevent>
            <el-form-item label="Agent Code">
              <el-input v-model="createForm.agentCode" placeholder="agent-1001" />
            </el-form-item>
            <el-form-item label="Agent Name">
              <el-input v-model="createForm.agentName" placeholder="Alice" />
            </el-form-item>
            <el-button type="primary" :loading="creating" @click="submitCreateAgent">
              Create Agent
            </el-button>
          </el-form>
        </div>
      </div>

      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Query Agent</h2>
          <el-form label-position="top" :model="queryForm" @submit.prevent>
            <el-form-item label="Agent ID">
              <el-input v-model="queryForm.agentId" placeholder="1" />
            </el-form-item>
            <el-button type="primary" :loading="querying" @click="submitQueryAgent">
              Query Agent
            </el-button>
          </el-form>

          <div v-if="agentDetail" class="result-box" style="margin-top: 20px">
            <p class="result-label">Agent Detail</p>
            <p class="result-value">{{ agentDetail.agentName }} / {{ agentDetail.agentCode }}</p>
            <p class="result-meta">Status: {{ agentDetail.status || "-" }}</p>
            <p class="result-meta">Enabled: {{ agentDetail.enabled === 1 ? "yes" : "no" }}</p>
            <p class="result-meta">
              Extensions:
              {{ agentDetail.extensionNos?.length ? agentDetail.extensionNos.join(", ") : "-" }}
            </p>
          </div>
        </div>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Bind Extension</h2>
          <el-form label-position="top" :model="bindForm" @submit.prevent>
            <el-form-item label="Agent ID">
              <el-input v-model="bindForm.agentId" placeholder="1" />
            </el-form-item>
            <el-form-item label="Extension">
              <el-input v-model="bindForm.extensionNo" placeholder="1001" />
            </el-form-item>
            <el-button type="primary" :loading="binding" @click="submitBindExtension">
              Bind Extension
            </el-button>
          </el-form>
        </div>
      </div>

      <div class="panel">
        <div class="panel-inner">
          <h2 class="panel-title">Unbind Extension</h2>
          <el-form label-position="top" :model="unbindForm" @submit.prevent>
            <el-form-item label="Agent ID">
              <el-input v-model="unbindForm.agentId" placeholder="1" />
            </el-form-item>
            <el-form-item label="Extension">
              <el-input v-model="unbindForm.extensionNo" placeholder="1001" />
            </el-form-item>
            <el-button :loading="unbinding" @click="submitUnbindExtension">
              Unbind Extension
            </el-button>
          </el-form>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { bindAgentExtension, createAgent, queryAgent, unbindAgentExtension } from "../api/call.js";

const createForm = reactive({
  agentCode: "",
  agentName: ""
});

const queryForm = reactive({
  agentId: ""
});

const bindForm = reactive({
  agentId: "",
  extensionNo: ""
});

const unbindForm = reactive({
  agentId: "",
  extensionNo: ""
});

const creating = ref(false);
const querying = ref(false);
const binding = ref(false);
const unbinding = ref(false);
const agentDetail = ref(null);

async function submitCreateAgent() {
  if (!createForm.agentCode || !createForm.agentName) {
    ElMessage.warning("Agent code and agent name are required");
    return;
  }

  creating.value = true;
  try {
    const result = await createAgent(createForm);
    handleAgentResult(result, "Agent created");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to create agent");
  } finally {
    creating.value = false;
  }
}

async function submitQueryAgent() {
  if (!queryForm.agentId) {
    ElMessage.warning("Agent ID is required");
    return;
  }

  querying.value = true;
  try {
    const result = await queryAgent(queryForm.agentId);
    handleAgentResult(result, "Agent loaded");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to query agent");
  } finally {
    querying.value = false;
  }
}

async function submitBindExtension() {
  if (!bindForm.agentId || !bindForm.extensionNo) {
    ElMessage.warning("Agent ID and extension are required");
    return;
  }

  binding.value = true;
  try {
    const result = await bindAgentExtension({
      agentId: Number(bindForm.agentId),
      extensionNo: bindForm.extensionNo
    });
    handleAgentResult(result, "Extension bound");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to bind extension");
  } finally {
    binding.value = false;
  }
}

async function submitUnbindExtension() {
  if (!unbindForm.agentId || !unbindForm.extensionNo) {
    ElMessage.warning("Agent ID and extension are required");
    return;
  }

  unbinding.value = true;
  try {
    const result = await unbindAgentExtension({
      agentId: Number(unbindForm.agentId),
      extensionNo: unbindForm.extensionNo
    });
    handleAgentResult(result, "Extension unbound");
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "Failed to unbind extension");
  } finally {
    unbinding.value = false;
  }
}

function handleAgentResult(result, successMessage) {
  if (result.code === 200) {
    agentDetail.value = result.data;
    ElMessage.success(successMessage);
    return;
  }
  ElMessage.error(result.msg || "Request failed");
}
</script>
