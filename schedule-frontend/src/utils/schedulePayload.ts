import type {
  CreateScheduleBatchRequest,
  FixedPeriodResponsibleRequest,
  FlexDurationRequest,
  ScheduleType
} from '../types/domain';

interface BaseScheduleInput {
  targetType: ScheduleType;
  groupId?: number;
  groupCode?: string;
  productTreeLevel?: number;
  productTreeCodeText?: string;
  productTreeNameText?: string;
  businessType: string;
  name: string;
  remark?: string;
  enterpriseId: string;
  creator: number;
  adminIdsText?: string;
  appIdsText?: string;
}

export interface FixedScheduleInput extends BaseScheduleInput {
  fixedShiftId: number;
  datesText: string;
  periodResponsibleMen: FixedPeriodResponsibleRequest[];
}

export interface FlexScheduleInput extends BaseScheduleInput {
  durations: FlexDurationRequest[];
}

export function buildFixedScheduleRequest(input: FixedScheduleInput): CreateScheduleBatchRequest {
  return withTargetFields(input, {
    scheduleType: input.targetType,
    shiftType: 'FIXED',
    businessType: input.businessType,
    name: input.name,
    remark: input.remark,
    enterpriseId: input.enterpriseId,
    creator: input.creator,
    fixedShiftId: input.fixedShiftId,
    dates: splitStrings(input.datesText),
    fixedResponsibleMen: input.periodResponsibleMen,
    adminIds: splitNumbers(input.adminIdsText),
    appIds: splitNumbers(input.appIdsText)
  });
}

export function buildFlexScheduleRequest(input: FlexScheduleInput): CreateScheduleBatchRequest {
  return withTargetFields(input, {
    scheduleType: input.targetType,
    shiftType: 'FLEX',
    businessType: input.businessType,
    name: input.name,
    remark: input.remark,
    enterpriseId: input.enterpriseId,
    creator: input.creator,
    flexDurations: input.durations,
    adminIds: splitNumbers(input.adminIdsText),
    appIds: splitNumbers(input.appIdsText)
  });
}

export function splitNumbers(text = ''): number[] {
  return splitStrings(text)
    .map(Number)
    .filter((value) => Number.isFinite(value));
}

export function splitStrings(text = ''): string[] {
  return text
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean);
}

function withTargetFields<T extends CreateScheduleBatchRequest>(input: BaseScheduleInput, payload: T): T {
  if (input.targetType === 'GROUP') {
    return {
      ...payload,
      groupId: input.groupId,
      groupCode: input.groupCode
    };
  }

  return {
    ...payload,
    productTreeLevel: input.productTreeLevel,
    productTreeCode: splitStrings(input.productTreeCodeText),
    productTreeName: splitStrings(input.productTreeNameText)
  };
}
