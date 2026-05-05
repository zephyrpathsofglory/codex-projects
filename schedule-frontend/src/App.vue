<script setup lang="ts">
import { computed, ref } from 'vue';
import { CalendarClock, Layers3, PhoneCall, Users, UserRoundCog } from 'lucide-vue-next';
import AppShell from './components/AppShell.vue';
import UsersView from './views/UsersView.vue';
import GroupsView from './views/GroupsView.vue';
import FixedShiftsView from './views/FixedShiftsView.vue';
import SchedulesView from './views/SchedulesView.vue';
import OncallsView from './views/OncallsView.vue';

type TabKey = 'users' | 'groups' | 'fixedShifts' | 'schedules' | 'oncalls';

const actorId = ref(1);
const activeTab = ref<TabKey>('schedules');

const tabs = [
  { key: 'oncalls' as const, label: 'Oncalls', icon: PhoneCall },
  { key: 'schedules' as const, label: 'Schedules', icon: CalendarClock },
  { key: 'fixedShifts' as const, label: 'Fixed Shifts', icon: Layers3 },
  { key: 'groups' as const, label: 'Groups', icon: UserRoundCog },
  { key: 'users' as const, label: 'Users', icon: Users }
];

const activeTitle = computed(() => tabs.find((tab) => tab.key === activeTab.value)?.label ?? 'Schedules');
</script>

<template>
  <AppShell
    v-model:actor-id="actorId"
    v-model:active-tab="activeTab"
    :tabs="tabs"
    :title="activeTitle"
  >
    <OncallsView v-if="activeTab === 'oncalls'" :actor-id="actorId" />
    <SchedulesView v-else-if="activeTab === 'schedules'" :actor-id="actorId" />
    <FixedShiftsView v-else-if="activeTab === 'fixedShifts'" />
    <GroupsView v-else-if="activeTab === 'groups'" :actor-id="actorId" />
    <UsersView v-else />
  </AppShell>
</template>
