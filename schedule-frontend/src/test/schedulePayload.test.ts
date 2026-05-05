import { describe, expect, it } from 'vitest';
import { buildFixedScheduleRequest, buildFlexScheduleRequest } from '../utils/schedulePayload';

describe('schedule payload builders', () => {
  it('builds fixed schedule batch payloads from dates and period assignments', () => {
    const payload = buildFixedScheduleRequest({
      targetType: 'GROUP',
      groupId: 10,
      groupCode: 'CORE',
      businessType: 'ops',
      name: 'support',
      enterpriseId: 'ent-1',
      creator: 7,
      fixedShiftId: 3,
      datesText: '2026-04-26, 2026-05-02',
      periodResponsibleMen: [
        { periodName: 'AM', firstResponsibleMan: 11, secondResponsibleMan: 12 }
      ],
      adminIdsText: '99,100'
    });

    expect(payload).toMatchObject({
      scheduleType: 'GROUP',
      shiftType: 'FIXED',
      groupId: 10,
      groupCode: 'CORE',
      fixedShiftId: 3,
      dates: ['2026-04-26', '2026-05-02'],
      adminIds: [99, 100]
    });
    expect(payload.fixedResponsibleMen).toEqual([
      { periodName: 'AM', firstResponsibleMan: 11, secondResponsibleMan: 12 }
    ]);
  });

  it('builds flex schedule batch payloads for product targets', () => {
    const payload = buildFlexScheduleRequest({
      targetType: 'PRODUCT',
      productTreeLevel: 2,
      productTreeCodeText: 'PT-A,PT-B',
      productTreeNameText: 'Tree A,Tree B',
      businessType: 'product',
      name: 'release',
      enterpriseId: 'ent-1',
      creator: 8,
      durations: [
        {
          startTimestamp: '2026-05-06T09:00',
          endTimestamp: '2026-05-06T11:00',
          periodName: 'triage',
          firstResponsibleMan: 21,
          secondResponsibleMan: 22
        }
      ],
      adminIdsText: '30'
    });

    expect(payload).toMatchObject({
      scheduleType: 'PRODUCT',
      shiftType: 'FLEX',
      productTreeLevel: 2,
      productTreeCode: ['PT-A', 'PT-B'],
      productTreeName: ['Tree A', 'Tree B'],
      adminIds: [30]
    });
    expect(payload.flexDurations?.[0]?.startTimestamp).toBe('2026-05-06T09:00');
  });
});
