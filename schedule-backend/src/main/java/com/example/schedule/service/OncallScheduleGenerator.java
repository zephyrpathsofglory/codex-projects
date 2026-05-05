package com.example.schedule.service;

import com.example.schedule.dto.CreateScheduleBatchRequest;
import com.example.schedule.dto.FixedPeriodResponsibleRequest;
import com.example.schedule.dto.FlexDurationRequest;
import com.example.schedule.model.FixedShift;
import com.example.schedule.model.FixedShiftPeriod;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.model.ScheduleType;
import com.example.schedule.model.ShiftType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class OncallScheduleGenerator {
    private final FixedShiftService fixedShiftService;

    public OncallScheduleGenerator(FixedShiftService fixedShiftService) {
        this.fixedShiftService = fixedShiftService;
    }

    public List<ScheduleEntity> generate(CreateScheduleBatchRequest request) {
        validateTarget(request);
        return switch (request.shiftType()) {
            case FLEX -> createFlexSchedules(request);
            case FIXED -> createFixedSchedules(request);
        };
    }

    public FixedShift fixedShiftOf(CreateScheduleBatchRequest request) {
        if (request.fixedShiftId() == null) {
            return null;
        }
        return fixedShiftService.get(request.fixedShiftId());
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
                LocalDateTime start = date.atTime(period.getStartTime());
                LocalDateTime end = date.atTime(period.getEndTime());
                if (!period.getEndTime().isAfter(period.getStartTime())) {
                    end = end.plusDays(1);
                }
                ScheduleEntity schedule = baseSchedule(request, ShiftType.FIXED);
                schedule.setShiftName(fixedShift.getShiftName());
                schedule.setPeriodName(period.getPeriodName());
                schedule.setStartTimestamp(start);
                schedule.setEndTimestamp(end);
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
