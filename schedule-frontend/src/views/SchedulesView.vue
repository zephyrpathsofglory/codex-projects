<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { Plus, RefreshCw, Trash2 } from 'lucide-vue-next';
import { api } from '../api/client';
import type { FixedPeriodResponsibleRequest, FlexDurationRequest, ScheduleEntity, ScheduleType, ShiftType } from '../types/domain';
import { buildFixedScheduleRequest, buildFlexScheduleRequest } from '../utils/schedulePayload';

const props = defineProps<{ actorId: number }>();

const schedules = ref<ScheduleEntity[]>([]);
const targetType = ref<ScheduleType>('GROUP');
const shiftType = ref<ShiftType>('FIXED');
const fixedResponsibleMen = ref<FixedPeriodResponsibleRequest[]>([
  { periodName: 'AM', firstResponsibleMan: 1, secondResponsibleMan: 2 }
]);
const flexDurations = ref<FlexDurationRequest[]>([
  {
    startTimestamp: '2026-05-06T09:00',
    endTimestamp: '2026-05-06T11:00',
    periodName: 'Triage',
    firstResponsibleMan: 1,
    secondResponsibleMan: 2
  }
]);
const form = reactive({
  groupId: 1,
  groupCode: '',
  productTreeLevel: 1,
  productTreeCodeText: '',
  productTreeNameText: '',
  businessType: '',
  name: '',
  remark: '',
  enterpriseId: '',
  creator: 1,
  fixedShiftId: 1,
  datesText: '2026-04-26,2026-05-02',
  adminIdsText: '',
  appIdsText: ''
});

const isFixed = computed(() => shiftType.value === 'FIXED');

async function load() {
  schedules.value = await api.listSchedules();
}

function addFixedResponsible() {
  fixedResponsibleMen.value.push({ periodName: '', firstResponsibleMan: undefined, secondResponsibleMan: undefined });
}

function addFlexDuration() {
  flexDurations.value.push({
    startTimestamp: '',
    endTimestamp: '',
    periodName: '',
    firstResponsibleMan: undefined,
    secondResponsibleMan: undefined
  });
}

async function createBatch() {
  const common = {
    targetType: targetType.value,
    groupId: form.groupId,
    groupCode: form.groupCode,
    productTreeLevel: form.productTreeLevel,
    productTreeCodeText: form.productTreeCodeText,
    productTreeNameText: form.productTreeNameText,
    businessType: form.businessType,
    name: form.name,
    remark: form.remark,
    enterpriseId: form.enterpriseId,
    creator: form.creator,
    adminIdsText: form.adminIdsText,
    appIdsText: form.appIdsText
  };
  const payload = isFixed.value
    ? buildFixedScheduleRequest({
        ...common,
        fixedShiftId: form.fixedShiftId,
        datesText: form.datesText,
        periodResponsibleMen: fixedResponsibleMen.value
      })
    : buildFlexScheduleRequest({
        ...common,
        durations: flexDurations.value
      });

  await api.createScheduleBatch(payload);
  await load();
}

async function remove(schedule: ScheduleEntity) {
  if (!schedule.id) return;
  await api.deleteSchedule(schedule.id, props.actorId);
  await load();
}

onMounted(load);
</script>

<template>
  <section class="resource-grid">
    <div class="panel">
      <div class="panel-header">
        <h2>Schedules</h2>
        <button class="icon-button" title="Refresh" type="button" @click="load">
          <RefreshCw :size="17" />
        </button>
      </div>

      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Target</th>
            <th>Shift</th>
            <th>Start</th>
            <th>End</th>
            <th>First</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="schedule in schedules" :key="schedule.id">
            <td>{{ schedule.id }}</td>
            <td>{{ schedule.name }}</td>
            <td>{{ schedule.scheduleType }}</td>
            <td>{{ schedule.shiftType }}</td>
            <td>{{ schedule.startTimestamp }}</td>
            <td>{{ schedule.endTimestamp }}</td>
            <td>{{ schedule.firstResponsibleMan }}</td>
            <td class="actions-cell">
              <button class="icon-button danger" title="Delete" type="button" @click="remove(schedule)">
                <Trash2 :size="16" />
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <aside class="panel side-panel">
      <div class="panel-header">
        <h2>Batch Create</h2>
      </div>

      <form class="stack-form" @submit.prevent="createBatch">
        <div class="segmented">
          <button :class="{ active: targetType === 'GROUP' }" type="button" @click="targetType = 'GROUP'">Group</button>
          <button :class="{ active: targetType === 'PRODUCT' }" type="button" @click="targetType = 'PRODUCT'">Product</button>
        </div>

        <div class="segmented">
          <button :class="{ active: shiftType === 'FIXED' }" type="button" @click="shiftType = 'FIXED'">Fixed</button>
          <button :class="{ active: shiftType === 'FLEX' }" type="button" @click="shiftType = 'FLEX'">Flex</button>
        </div>

        <div class="form-grid two">
          <input v-model="form.name" required placeholder="name" />
          <input v-model="form.businessType" required placeholder="business type" />
          <input v-model="form.enterpriseId" required placeholder="enterprise id" />
          <input v-model.number="form.creator" required min="1" type="number" placeholder="creator" />
          <input v-model="form.adminIdsText" placeholder="admin ids" />
          <input v-model="form.appIdsText" placeholder="app ids" />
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

        <template v-if="isFixed">
          <div class="form-grid two">
            <input v-model.number="form.fixedShiftId" required min="1" type="number" placeholder="fixed shift id" />
            <input v-model="form.datesText" required placeholder="2026-04-26,2026-05-02" />
          </div>
          <div class="period-list">
            <div v-for="(item, index) in fixedResponsibleMen" :key="index" class="period-row">
              <input v-model="item.periodName" required placeholder="period" />
              <input v-model.number="item.firstResponsibleMan" min="1" type="number" placeholder="first" />
              <input v-model.number="item.secondResponsibleMan" min="1" type="number" placeholder="second" />
            </div>
          </div>
          <button class="ghost-button" type="button" @click="addFixedResponsible">
            <Plus :size="17" />
            Responsible
          </button>
        </template>

        <template v-else>
          <div class="period-list">
            <div v-for="(item, index) in flexDurations" :key="index" class="duration-row">
              <input v-model="item.periodName" required placeholder="period" />
              <input v-model="item.startTimestamp" required type="datetime-local" />
              <input v-model="item.endTimestamp" required type="datetime-local" />
              <input v-model.number="item.firstResponsibleMan" min="1" type="number" placeholder="first" />
              <input v-model.number="item.secondResponsibleMan" min="1" type="number" placeholder="second" />
            </div>
          </div>
          <button class="ghost-button" type="button" @click="addFlexDuration">
            <Plus :size="17" />
            Duration
          </button>
        </template>

        <button class="primary-button" type="submit">
          <Plus :size="17" />
          Create Batch
        </button>
      </form>
    </aside>
  </section>
</template>
