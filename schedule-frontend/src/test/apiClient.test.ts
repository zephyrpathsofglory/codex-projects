import { afterEach, describe, expect, it, vi } from 'vitest';
import { createApiClient } from '../api/client';

describe('api client', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('sends X-User-Id for group updates', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response('{}', { status: 200 }));
    const api = createApiClient('http://localhost:8080', fetchMock);

    await api.updateGroup(12, 42, { name: 'Core' });

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8080/groups/12', expect.objectContaining({
      method: 'PUT',
      headers: expect.objectContaining({ 'X-User-Id': '42' })
    }));
  });

  it('sends X-User-Id for schedule deletes', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(null, { status: 200 }));
    const api = createApiClient('http://localhost:8080/', fetchMock);

    await api.deleteSchedule(9, 77);

    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8080/schedules/9', expect.objectContaining({
      method: 'DELETE',
      headers: expect.objectContaining({ 'X-User-Id': '77' })
    }));
  });
});
