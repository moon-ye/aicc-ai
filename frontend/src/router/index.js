import { createRouter, createWebHistory } from "vue-router";
import OutboundCall from "../views/OutboundCall.vue";
import CallLog from "../views/CallLog.vue";
import AgentConsole from "../views/AgentConsole.vue";
import TransferConsole from "../views/TransferConsole.vue";
import AiProviders from "../views/AiProviders.vue";
import CallAssets from "../views/CallAssets.vue";
import ScenarioConsole from "../views/ScenarioConsole.vue";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/", name: "outbound", component: OutboundCall },
    { path: "/logs", name: "logs", component: CallLog },
    { path: "/agents", name: "agents", component: AgentConsole },
    { path: "/transfer", name: "transfer", component: TransferConsole },
    { path: "/assets", name: "assets", component: CallAssets },
    { path: "/scenarios", name: "scenarios", component: ScenarioConsole },
    { path: "/providers", name: "providers", component: AiProviders }
  ]
});

export default router;
