<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-badge">AI</span>
        <div>
          <p class="brand-title">Call Center</p>
          <p class="brand-subtitle">Phase 3 Console</p>
        </div>
      </div>

      <nav class="nav">
        <RouterLink class="nav-link" to="/">Outbound</RouterLink>
        <RouterLink class="nav-link" to="/logs">Call Logs</RouterLink>
        <RouterLink class="nav-link" to="/agents">Agents</RouterLink>
        <RouterLink class="nav-link" to="/transfer">Transfer</RouterLink>
        <RouterLink class="nav-link" to="/assets">Assets</RouterLink>
        <RouterLink class="nav-link" to="/scenarios">Scenarios</RouterLink>
        <RouterLink class="nav-link" to="/providers">AI Providers</RouterLink>
      </nav>
    </aside>

    <main class="content">
      <RouterView />
    </main>
  </div>
</template>

<script setup>
import { RouterLink, RouterView } from "vue-router";
</script>
