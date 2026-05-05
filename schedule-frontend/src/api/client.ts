import type {
  CreateScheduleBatchRequest,
  FixedShift,
  FixedShiftPeriod,
  FixedShiftRequest,
  GroupEntity,
  OncallEntity,
  ScheduleEntity,
  UserEntity
} from '../types/domain';

type FetchLike = typeof fetch;

export function createApiClient(baseUrl: string, fetcher: FetchLike = fetch) {
  const root = baseUrl.replace(/\/$/, '');

  async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
    const response = await fetcher(`${root}${path}`, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers ?? {})
      }
    });

    if (!response.ok) {
      const text = await response.text();
      throw new Error(text || `Request failed with ${response.status}`);
    }

    if (response.status === 204 || options.method === 'DELETE') {
      return undefined as T;
    }

    return response.json() as Promise<T>;
  }

  return {
    listUsers: () => request<UserEntity[]>('/users'),
    createUser: (body: UserEntity) => request<UserEntity>('/users', jsonPost(body)),
    listGroups: () => request<GroupEntity[]>('/groups'),
    createGroup: (body: GroupEntity) => request<GroupEntity>('/groups', jsonPost(body)),
    updateGroup: (id: number, actorId: number, body: Partial<GroupEntity>) =>
      request<GroupEntity>(`/groups/${id}`, jsonPut(body, actorId)),
    deleteGroup: (id: number, actorId: number) =>
      request<void>(`/groups/${id}`, { method: 'DELETE', headers: actorHeader(actorId) }),
    createFixedShift: (body: FixedShiftRequest) =>
      request<FixedShift>('/fixed-shifts', jsonPost(body)),
    getFixedShiftPeriods: (id: number) =>
      request<FixedShiftPeriod[]>(`/fixed-shifts/${id}/periods`),
    listOncalls: () => request<OncallEntity[]>('/oncalls'),
    createOncall: (body: CreateScheduleBatchRequest) =>
      request<OncallEntity>('/oncalls', jsonPost(body)),
    updateOncall: (id: number, actorId: number, body: CreateScheduleBatchRequest) =>
      request<OncallEntity>(`/oncalls/${id}`, jsonPut(body, actorId)),
    getOncallSchedules: (id: number) =>
      request<ScheduleEntity[]>(`/oncalls/${id}/schedules`),
    importLegacyOncalls: () => request<OncallEntity[]>('/oncalls/import-legacy', { method: 'POST' }),
    listSchedules: () => request<ScheduleEntity[]>('/schedules'),
    createScheduleBatch: (body: CreateScheduleBatchRequest) =>
      request<ScheduleEntity[]>('/schedules/batch', jsonPost(body)),
    updateSchedule: (id: number, actorId: number, body: Partial<ScheduleEntity>) =>
      request<ScheduleEntity>(`/schedules/${id}`, jsonPut(body, actorId)),
    deleteSchedule: (id: number, actorId: number) =>
      request<void>(`/schedules/${id}`, { method: 'DELETE', headers: actorHeader(actorId) })
  };
}

export const api = createApiClient(import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080');

function jsonPost(body: unknown): RequestInit {
  return {
    method: 'POST',
    body: JSON.stringify(body)
  };
}

function jsonPut(body: unknown, actorId: number): RequestInit {
  return {
    method: 'PUT',
    body: JSON.stringify(body),
    headers: actorHeader(actorId)
  };
}

function actorHeader(actorId: number): HeadersInit {
  return { 'X-User-Id': String(actorId) };
}
