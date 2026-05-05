<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { Plus, RefreshCw, Trash2 } from 'lucide-vue-next';
import { api } from '../api/client';
import type { GroupEntity } from '../types/domain';
import { splitNumbers, splitStrings } from '../utils/schedulePayload';

const props = defineProps<{ actorId: number }>();

const groups = ref<GroupEntity[]>([]);
const error = ref('');
const form = reactive({
  name: '',
  groupCode: '',
  groupOwner: 1,
  memberIdsText: '',
  businessType: '',
  enterpriseId: ''
});

async function load() {
  error.value = '';
  groups.value = await api.listGroups();
}

async function create() {
  error.value = '';
  await api.createGroup({
    name: form.name,
    groupCode: form.groupCode,
    groupOwner: form.groupOwner,
    memberIds: splitNumbers(form.memberIdsText),
    businessType: form.businessType,
    enterpriseId: form.enterpriseId,
    productTreeCode: splitStrings(''),
    productTreeName: splitStrings('')
  });
  form.name = '';
  form.groupCode = '';
  form.memberIdsText = '';
  await load();
}

async function remove(group: GroupEntity) {
  if (!group.id) return;
  error.value = '';
  await api.deleteGroup(group.id, props.actorId);
  await load();
}

onMounted(load);
</script>

<template>
  <section class="resource-grid single">
    <div class="panel">
      <div class="panel-header">
        <h2>Groups</h2>
        <button class="icon-button" title="Refresh" type="button" @click="load">
          <RefreshCw :size="17" />
        </button>
      </div>

      <form class="form-grid" @submit.prevent="create">
        <input v-model="form.name" required placeholder="name" />
        <input v-model="form.groupCode" required placeholder="group code" />
        <input v-model.number="form.groupOwner" min="1" type="number" placeholder="owner id" />
        <input v-model="form.memberIdsText" placeholder="member ids: 2,3" />
        <input v-model="form.businessType" placeholder="business type" />
        <input v-model="form.enterpriseId" placeholder="enterprise id" />
        <button class="primary-button" type="submit">
          <Plus :size="17" />
          Add Group
        </button>
      </form>

      <p v-if="error" class="error">{{ error }}</p>

      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Code</th>
            <th>Owner</th>
            <th>Members</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="group in groups" :key="group.id">
            <td>{{ group.id }}</td>
            <td>{{ group.name }}</td>
            <td>{{ group.groupCode }}</td>
            <td>{{ group.groupOwner }}</td>
            <td>{{ group.memberIds?.join(', ') }}</td>
            <td class="actions-cell">
              <button class="icon-button danger" title="Delete" type="button" @click="remove(group)">
                <Trash2 :size="16" />
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
