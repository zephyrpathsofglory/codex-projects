<script setup lang="ts">
import { reactive, ref } from 'vue';
import { Plus, Trash2 } from 'lucide-vue-next';
import { api } from '../api/client';
import type { FixedShiftPeriodRequest } from '../types/domain';

const createdShiftId = ref<number>();
const periods = ref<FixedShiftPeriodRequest[]>([
  { periodName: 'AM', startTime: '09:00', endTime: '12:00' }
]);
const form = reactive({
  shiftName: '',
  remark: ''
});

function addPeriod() {
  periods.value.push({ periodName: '', startTime: '13:00', endTime: '18:00' });
}

function removePeriod(index: number) {
  periods.value.splice(index, 1);
}

async function create() {
  const shift = await api.createFixedShift({
    shiftName: form.shiftName,
    remark: form.remark,
    periods: periods.value
  });
  createdShiftId.value = shift.id;
  form.shiftName = '';
  form.remark = '';
}
</script>

<template>
  <section class="resource-grid single">
    <div class="panel">
      <div class="panel-header">
        <h2>Fixed Shifts</h2>
        <button class="ghost-button" type="button" @click="addPeriod">
          <Plus :size="17" />
          Period
        </button>
      </div>

      <form class="stack-form" @submit.prevent="create">
        <div class="form-grid two">
          <input v-model="form.shiftName" required placeholder="shift name" />
          <input v-model="form.remark" placeholder="remark" />
        </div>

        <div class="period-list">
          <div v-for="(period, index) in periods" :key="index" class="period-row">
            <input v-model="period.periodName" required placeholder="period name" />
            <input v-model="period.startTime" required type="time" />
            <input v-model="period.endTime" required type="time" />
            <button class="icon-button danger" title="Remove" type="button" @click="removePeriod(index)">
              <Trash2 :size="16" />
            </button>
          </div>
        </div>

        <button class="primary-button" type="submit">
          <Plus :size="17" />
          Save Shift
        </button>
      </form>

      <p v-if="createdShiftId" class="notice">Created fixed shift #{{ createdShiftId }}</p>
    </div>
  </section>
</template>
