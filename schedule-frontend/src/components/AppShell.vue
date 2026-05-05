<script setup lang="ts">
import type { Component } from 'vue';

defineProps<{
  tabs: Array<{ key: string; label: string; icon: Component }>;
  title: string;
}>();

const actorId = defineModel<number>('actorId', { required: true });
const activeTab = defineModel<string>('activeTab', { required: true });
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-mark">SC</span>
        <div>
          <strong>Schedule Console</strong>
          <small>Operations</small>
        </div>
      </div>

      <nav class="nav-list">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          :class="['nav-button', { active: activeTab === tab.key }]"
          type="button"
          @click="activeTab = tab.key"
        >
          <component :is="tab.icon" :size="18" />
          <span>{{ tab.label }}</span>
        </button>
      </nav>
    </aside>

    <main class="main-panel">
      <header class="topbar">
        <div>
          <p class="eyebrow">Workspace</p>
          <h1>{{ title }}</h1>
        </div>
        <label class="actor-control">
          <span>Actor ID</span>
          <input v-model.number="actorId" min="1" type="number" />
        </label>
      </header>

      <slot />
    </main>
  </div>
</template>
