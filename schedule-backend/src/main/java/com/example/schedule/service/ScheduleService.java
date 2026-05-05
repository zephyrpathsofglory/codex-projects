package com.example.schedule.service;

import com.example.schedule.dto.CreateScheduleBatchRequest;
import com.example.schedule.dto.FixedPeriodResponsibleRequest;
import com.example.schedule.dto.FlexDurationRequest;
import com.example.schedule.dto.ScheduleDetailResponse;
import com.example.schedule.mapper.ScheduleMapper;
import com.example.schedule.model.FixedShift;
import com.example.schedule.model.FixedShiftPeriod;
import com.example.schedule.model.GroupEntity;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.model.ScheduleType;
import com.example.schedule.model.ShiftType;
import com.example.schedule.model.UserEntity;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScheduleService {
    private final ScheduleMapper scheduleMapper;
    private final FixedShiftService fixedShiftService;

    public ScheduleService(ScheduleMapper scheduleMapper, FixedShiftService fixedShiftService) {
        this.scheduleMapper = scheduleMapper;
        this.fixedShiftService = fixedShiftService;
    }

    @Transactional
    public List<ScheduleEntity> createBatch(CreateScheduleBatchRequest request) {
        validateTarget(request);
        List<ScheduleEntity> schedules = switch (request.shiftType()) {
            case FLEX -> createFlexSchedules(request);
            case FIXED -> createFixedSchedules(request);
        };
        schedules.forEach(scheduleMapper::insert);
        return schedules;
    }

    public ScheduleEntity get(Long id) {
        return scheduleMapper.selectById(id);
    }

    public List<ScheduleEntity> list() {
        return scheduleMapper.selectList(null);
    }

    public ScheduleEntity update(Long id, ScheduleEntity update) {
        update.setId(id);
        scheduleMapper.updateById(update);
        return scheduleMapper.selectById(id);
    }

    public void delete(Long id) {
        scheduleMapper.deleteById(id);
    }

    public List<ScheduleDetailResponse> listDetails() {
        return scheduleMapper.selectJoinList(ScheduleDetailResponse.class,
                new MPJLambdaWrapper<ScheduleEntity>()
                        .selectAll(ScheduleEntity.class)
                        .selectAs(GroupEntity::getName, ScheduleDetailResponse::getGroupName)
                        .selectAs(UserEntity::getAccount, ScheduleDetailResponse::getFirstResponsibleAccount)
                        .leftJoin(GroupEntity.class, GroupEntity::getId, ScheduleEntity::getGroupId)
                        .leftJoin(UserEntity.class, UserEntity::getId, ScheduleEntity::getFirstResponsibleMan));
    }

    private List<ScheduleEntity> createFlexSchedules(CreateScheduleBatchRequest request) {
        if (request.flexDurations() == null || request.flexDurations().isEmpty()) {
            throw new IllegalArgumentException("flex schedule requires durations");
        }
        return request.flexDurations().stream()
                .map(duration -> {
                    if (duration.startTimestamp() == null
                            || duration.endTimestamp() == null
                            || !duration.startTimestamp().isBefore(duration.endTimestamp())) {
                        throw new IllegalArgumentException("flex duration start must be before end");
                    }
                    ScheduleEntity schedule = baseSchedule(request, ShiftType.FLEX);
                    schedule.setStartTimestamp(duration.startTimestamp());
                    schedule.setEndTimestamp(duration.endTimestamp());
                    schedule.setPeriodName(duration.periodName());
                    schedule.setFirstResponsibleMan(duration.firstResponsibleMan());
                    schedule.setSecondResponsibleMan(duration.secondResponsibleMan());
                    return schedule;
                })
                .toList();
    }

    private List<ScheduleEntity> createFixedSchedules(CreateScheduleBatchRequest request) {
        if (request.fixedShiftId() == null || request.dates() == null || request.dates().isEmpty()) {
            throw new IllegalArgumentException("fixed schedule requires fixedShiftId and dates");
        }
        FixedShift fixedShift = fixedShiftService.get(request.fixedShiftId());
        if (fixedShift == null) {
            throw new IllegalArgumentException("fixed shift not found");
        }
        List<FixedShiftPeriod> periods = fixedShiftService.periodsOf(request.fixedShiftId());
        Map<String, FixedPeriodResponsibleRequest> responsibleByPeriod = request.fixedResponsibleMen() == null
                ? Map.of()
                : request.fixedResponsibleMen().stream()
                .collect(Collectors.toMap(FixedPeriodResponsibleRequest::periodName, Function.identity()));

        List<ScheduleEntity> schedules = new ArrayList<>();
        for (LocalDate date : request.dates()) {
            for (FixedShiftPeriod period : periods) {
                FixedPeriodResponsibleRequest responsible = responsibleByPeriod.get(period.getPeriodName());
                ScheduleEntity schedule = baseSchedule(request, ShiftType.FIXED);
                schedule.setShiftName(fixedShift.getShiftName());
                schedule.setPeriodName(period.getPeriodName());
                schedule.setStartTimestamp(date.atTime(period.getStartTime()));
                schedule.setEndTimestamp(date.atTime(period.getEndTime()));
                schedule.setFirstResponsibleMan(responsible == null ? null : responsible.firstResponsibleMan());
                schedule.setSecondResponsibleMan(responsible == null ? null : responsible.secondResponsibleMan());
                schedules.add(schedule);
            }
        }
        return schedules;
    }

    private ScheduleEntity baseSchedule(CreateScheduleBatchRequest request, ShiftType shiftType) {
        ScheduleEntity schedule = new ScheduleEntity();
        schedule.setScheduleType(request.scheduleType());
        schedule.setShiftType(shiftType);
        schedule.setGroupId(request.groupId());
        schedule.setGroupCode(request.groupCode());
        schedule.setProductTreeLevel(request.productTreeLevel());
        schedule.setProductTreeCode(request.productTreeCode());
        schedule.setProductTreeName(request.productTreeName());
        schedule.setBusinessType(request.businessType());
        schedule.setName(request.name());
        schedule.setRemark(request.remark());
        schedule.setEnterpriseId(request.enterpriseId());
        schedule.setCreator(request.creator());
        schedule.setAdminIds(request.adminIds() == null ? List.of() : request.adminIds());
        schedule.setAppIds(request.appIds() == null ? List.of() : request.appIds());
        return schedule;
    }

    private void validateTarget(CreateScheduleBatchRequest request) {
        if (request.scheduleType() == ScheduleType.GROUP) {
            if (request.groupId() == null || request.groupCode() == null || request.groupCode().isBlank()) {
                throw new IllegalArgumentException("group schedule requires groupId and groupCode");
            }
            return;
        }
        if (request.scheduleType() == ScheduleType.PRODUCT) {
            if (request.productTreeLevel() == null
                    || request.productTreeCode() == null
                    || request.productTreeCode().isEmpty()
                    || request.productTreeName() == null
                    || request.productTreeName().isEmpty()) {
                throw new IllegalArgumentException("product schedule requires product tree fields");
            }
            return;
        }
        throw new IllegalArgumentException("scheduleType is required");
    }
}
