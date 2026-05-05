export type ScheduleType = 'GROUP' | 'PRODUCT';
export type ShiftType = 'FLEX' | 'FIXED';

export interface UserEntity {
  id?: number;
  account: string;
}

export interface GroupEntity {
  id?: number;
  name: string;
  nameEn?: string;
  groupCode: string;
  groupOwner?: number;
  groupType?: string;
  businessType?: string;
  businessSubType?: string;
  description?: string;
  remark?: string;
  enterpriseId?: string;
  productTreeLevel?: number;
  productTreeCode?: string[];
  productTreeName?: string[];
  memberIds?: number[];
}

export interface FixedShiftPeriodRequest {
  periodName: string;
  startTime: string;
  endTime: string;
}

export interface FixedShiftRequest {
  shiftName: string;
  remark?: string;
  periods: FixedShiftPeriodRequest[];
}

export interface FixedShift {
  id?: number;
  shiftName: string;
  remark?: string;
}

export interface FixedShiftPeriod {
  id?: number;
  fixedShiftId: number;
  periodName: string;
  startTime: string;
  endTime: string;
}

export interface FlexDurationRequest {
  startTimestamp: string;
  endTimestamp: string;
  periodName: string;
  firstResponsibleMan?: number;
  secondResponsibleMan?: number;
}

export interface FixedPeriodResponsibleRequest {
  periodName: string;
  firstResponsibleMan?: number;
  secondResponsibleMan?: number;
}

export interface CreateScheduleBatchRequest {
  scheduleType: ScheduleType;
  shiftType: ShiftType;
  groupId?: number;
  groupCode?: string;
  productTreeLevel?: number;
  productTreeCode?: string[];
  productTreeName?: string[];
  businessType: string;
  name: string;
  remark?: string;
  enterpriseId: string;
  creator: number;
  fixedShiftId?: number;
  dates?: string[];
  fixedResponsibleMen?: FixedPeriodResponsibleRequest[];
  flexDurations?: FlexDurationRequest[];
  adminIds: number[];
  appIds?: number[];
}

export interface ScheduleEntity extends CreateScheduleBatchRequest {
  id?: number;
  startTimestamp?: string;
  endTimestamp?: string;
  shiftName?: string;
  periodName?: string;
  firstResponsibleMan?: number;
  secondResponsibleMan?: number;
}

export interface OncallEntity {
  id?: number;
  scheduleType: ScheduleType;
  shiftType: ShiftType;
  groupId?: number;
  groupCode?: string;
  productTreeLevel?: number;
  productTreeCode?: string[];
  productTreeName?: string[];
  businessType: string;
  name: string;
  remark?: string;
  enterpriseId: string;
  creator: number;
  fixedShiftId?: number;
  fixedShiftName?: string;
  dates?: string[];
  fixedResponsibleMenJson?: string;
  flexDurationsJson?: string;
  adminIds?: number[];
  appIds?: number[];
  legacyImported?: boolean;
  createdAt?: string;
  updatedAt?: string;
}
