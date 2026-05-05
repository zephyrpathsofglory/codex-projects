<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { Import, Plus, RefreshCw } from 'lucide-vue-next';
import { api } from '../api/client';
import type { FixedPeriodResponsibleRequest, OncallEntity, ScheduleEntity, ScheduleType } from '../types/domain';
import { buildFixedScheduleRequest } from '../utils/schedulePayload';

const props = defineProps<{ actorId: number }>();

const oncalls = ref<OncallEntity[]>([]);
const selectedSchedules = ref<ScheduleEntity[]>([]);
const targetType = ref<ScheduleType>('GROUP');
const fixedResponsibleMen = ref<FixedPeriodResponsibleRequest[]>([
  { periodName: 'AM', firstResponsibleMan: 1, secondResponsibleMan: 2 },
  { periodName: 'PM', firstResponsibleMan: 1, secondResponsibleMan: 2 }
]);
const form = reactive({
  editId: undefined as number | undefined,
  groupId: 1,
  groupCode: '',
  productTreeLevel: 1,
  productTreeCodeText: '',
  productTreeNameText: '',
  businessType: '',
  name: '',
  enterpriseId: '',
  creator: 1,
  fixedShiftId: 1,
  datesText: '2026-05-30,2026-06-01',
  adminIdsText: ''
});

async function load() {
  oncalls.value = await api.listOncalls();
}

async function save() {
  const payload = buildFixedScheduleRequest({
    targetType: targetType.value,
    groupId: form.groupId,
    groupCode: form.groupCode,
    productTreeLevel: form.productTreeLevel,
    productTreeCodeText: form.productTreeCodeText,
    productTreeNameText: form.productTreeNameText,
    businessType: form.businessType,
    name: form.name,
    enterpriseId: form.enterpriseId,
    creator: form.creator,
    fixedShiftId: form.fixedShiftId,
    datesText: form.datesText,
    periodResponsibleMen: fixedResponsibleMen.value,
    adminIdsText: form.adminIdsText
  });

  if (form.editId) {
    await api.updateOncall(form.editId, props.actorId, payload);
  } else {
    await api.createOncall(payload);
  }
  form.editId = undefined;
  await load();
}

async function edit(oncall: OncallEntity) {
  form.editId = oncall.id;
  targetType.value = oncall.scheduleType;
  form.groupId = oncall.groupId ?? 1;
  form.groupCode = oncall.groupCode ?? '';
  form.productTreeLevel = oncall.productTreeLevel ?? 1;
  form.productTreeCodeText = oncall.productTreeCode?.join(',') ?? '';
  form.productTreeNameText = oncall.productTreeName?.join(',') ?? '';
  form.businessType = oncall.businessType;
  form.name = oncall.name;
  form.enterpriseId = oncall.enterpriseId;
  form.creator = oncall.creator;
  form.fixedShiftId = oncall.fixedShiftId ?? 1;
  form.datesText = oncall.dates?.join(',') ?? '';
  form.adminIdsText = oncall.adminIds?.join(',') ?? '';
  await viewSchedules(oncall);
}

async function viewSchedules(oncall: OncallEntity) {
  if (!oncall.id) return;
  selectedSchedules.value = await api.getOncallSchedules(oncall.id);
}

async function importLegacy() {
  await api.importLegacyOncalls();
  await load();
}

onMounted(load);
</script>

<template>
  <section class="resource-grid">
    <div class="panel">
      <div class="panel-header">
        <h2>Oncalls</h2>
        <div class="toolbar">
          <button class="icon-button" title="Import legacy schedules" type="button" @click="importLegacy">
            <Import :size="17" />
          </button>
          <button class="icon-button" title="Refresh" type="button" @click="load">
            <RefreshCw :size="17" />
          </button>
        </div>
      </div>

      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Target</th>
            <th>Business</th>
            <th>Fixed Shift</th>
            <th>Dates</th>
            <th>Legacy</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="oncall in oncalls" :key="oncall.id" @click="viewSchedules(oncall)" @dblclick="edit(oncall)">
            <td>{{ oncall.id }}</td>
            <td>{{ oncall.name }}</td>
            <td>{{ oncall.scheduleType }}</td>
            <td>{{ oncall.businessType }}</td>
            <td>{{ oncall.fixedShiftName || oncall.fixedShiftId }}</td>
            <td>{{ oncall.dates?.join(', ') }}</td>
            <td>{{ oncall.legacyImported ? 'Yes' : 'No' }}</td>
          </tr>
        </tbody>
      </table>

      <div class="subsection">
        <h2>Generated Schedules</h2>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Period</th>
              <th>Start</th>
              <th>End</th>
              <th>First</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="schedule in selectedSchedules" :key="schedule.id">
              <td>{{ schedule.id }}</td>
              <td>{{ schedule.periodName }}</td>
              <td>{{ schedule.startTimestamp }}</td>
              <td>{{ schedule.endTimestamp }}</td>
              <td>{{ schedule.firstResponsibleMan }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <aside class="panel side-panel">
      <div class="panel-header">
        <h2>{{ form.editId ? 'Edit Oncall' : 'Create Oncall' }}</h2>
      </div>
      <form class="stack-form" @submit.prevent="save">
        <div class="segmented">
          <button :class="{ active: targetType === 'GROUP' }" type="button" @click="targetType = 'GROUP'">Group</button>
          <button :class="{ active: targetType === 'PRODUCT' }" type="button" @click="targetType = 'PRODUCT'">Product</button>
        </div>
        <div class="form-grid two">
          <input v-model="form.name" required placeholder="name" />
          <input v-model="form.businessType" required placeholder="business type" />
          <input v-model="form.enterpriseId" required placeholder="enterprise id" />
          <input v-model.number="form.creator" required min="1" type="number" placeholder="creator" />
          <input v-model.number="form.fixedShiftId" required min="1" type="number" placeholder="fixed shift id" />
          <input v-model="form.datesText" required placeholder="2026-05-30,2026-06-01" />
          <input v-model="form.adminIdsText" placeholder="admin ids" />
        </div>
        <div v-if="targetType === 'GROUP'" class="form-grid two">
          <input v-model.number="form.groupId" required min="1" type="number" placeholder="group id" />
          <input v-model="form.groupCode" required placeholder="group code" />
        </div>
        <div v-else class="form-grid two">
          <input v-model.number="form.productTreeLevel" required min="1" type="number" placeholder="tree level" />
          <input v-model="form.productTreeCodeText" required placeholder="tree codes" />
          <input v-model="form.productTreeNameText" required placeholder="tree names" />
        </div>
        <button class="primary-button" type="submit">
          <Plus :size="17" />
          Save Oncall
        </button>
      </form>
    </aside>
  </section>
</template>
