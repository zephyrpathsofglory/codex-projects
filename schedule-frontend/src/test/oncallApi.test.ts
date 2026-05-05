import { afterEach, describe, expect, it, vi } from 'vitest';
import { createApiClient } from '../api/client';

describe('oncall api client', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('creates oncalls through the oncall endpoint', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response('{"id":5}', { status: 200 }));
    const api = createApiClient('http://localhost:8080', fetchMock);

    await api.createOncall({
      scheduleType: 'GROUP',
      shiftType: 'FIXED',
      groupId: 1,
      groupCode: 'CORE',
      businessType: 'ops',
      name: 'day',
      enterpriseId: 'ent',
      creator: 1,
      fixedShiftId: 2,
      dates: ['2026-05-30'],
      fixedResponsibleMen: [],
      adminIds: []
    });

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8080/oncalls', expect.objectContaining({
      method: 'POST'
    }));
  });

  it('updates oncalls with actor permissions header', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response('{"id":5}', { status: 200 }));
    const api = createApiClient('http://localhost:8080', fetchMock);

    await api.updateOncall(5, 9, {
      scheduleType: 'GROUP',
      shiftType: 'FIXED',
      groupId: 1,
      groupCode: 'CORE',
      businessType: 'ops',
      name: 'day',
      enterpriseId: 'ent',
      creator: 9,
      fixedShiftId: 2,
      dates: ['2026-06-02'],
      fixedResponsibleMen: [],
      adminIds: []
    });

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8080/oncalls/5', expect.objectContaining({
      method: 'PUT',
      headers: expect.objectContaining({ 'X-User-Id': '9' })
    }));
  });
});
