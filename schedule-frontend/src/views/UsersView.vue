<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { Plus, RefreshCw } from 'lucide-vue-next';
import { api } from '../api/client';
import type { UserEntity } from '../types/domain';

const users = ref<UserEntity[]>([]);
const form = reactive<UserEntity>({ account: '' });
const error = ref('');

async function load() {
  error.value = '';
  users.value = await api.listUsers();
}

async function create() {
  error.value = '';
  await api.createUser({ account: form.account });
  form.account = '';
  await load();
}

onMounted(load);
</script>

<template>
  <section class="resource-grid single">
    <div class="panel">
      <div class="panel-header">
        <h2>Users</h2>
        <button class="icon-button" title="Refresh" type="button" @click="load">
          <RefreshCw :size="17" />
        </button>
      </div>

      <form class="inline-form" @submit.prevent="create">
        <input v-model="form.account" required placeholder="account" />
        <button class="primary-button" type="submit">
          <Plus :size="17" />
          Add
        </button>
      </form>

      <p v-if="error" class="error">{{ error }}</p>

      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>Account</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.account }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
