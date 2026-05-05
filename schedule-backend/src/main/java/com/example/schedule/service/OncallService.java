package com.example.schedule.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.schedule.dto.CreateScheduleBatchRequest;
import com.example.schedule.mapper.OncallMapper;
import com.example.schedule.mapper.ScheduleMapper;
import com.example.schedule.model.FixedShift;
import com.example.schedule.model.OncallEntity;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.model.ScheduleType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.stream.Collectors;

@Service
public class OncallService {
    private final OncallMapper oncallMapper;
    private final ScheduleMapper scheduleMapper;
    private final OncallScheduleGenerator generator;
    private final PermissionService permissionService;
    private final ObjectMapper objectMapper;

    public OncallService(
            OncallMapper oncallMapper,
            ScheduleMapper scheduleMapper,
            OncallScheduleGenerator generator,
            PermissionService permissionService,
            ObjectMapper objectMapper
    ) {
        this.oncallMapper = oncallMapper;
        this.scheduleMapper = scheduleMapper;
        this.generator = generator;
        this.permissionService = permissionService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OncallEntity create(CreateScheduleBatchRequest request) {
        OncallEntity oncall = snapshotOf(request, false);
        oncallMapper.insert(oncall);
        insertGeneratedSchedules(oncall.getId(), request);
        return oncall;
    }

    @Transactional
    public OncallEntity update(Long id, Long actorId, CreateScheduleBatchRequest request) {
        OncallEntity existing = get(id);
        if (!canUpdate(existing, actorId)) {
            throw new IllegalArgumentException("actor cannot update oncall");
        }
        OncallEntity update = snapshotOf(request, false);
        update.setId(id);
        update.setCreatedAt(existing.getCreatedAt());
        update.setUpdatedAt(LocalDateTime.now());
        oncallMapper.updateById(update);
        scheduleMapper.delete(new LambdaQueryWrapper<ScheduleEntity>().eq(ScheduleEntity::getOncallId, id));
        insertGeneratedSchedules(id, request);
        return oncallMapper.selectById(id);
    }

    public OncallEntity get(Long id) {
        return oncallMapper.selectById(id);
    }

    public List<OncallEntity> list() {
        return oncallMapper.selectList(null);
    }

    public List<ScheduleEntity> schedulesOf(Long oncallId) {
        return scheduleMapper.selectList(new LambdaQueryWrapper<ScheduleEntity>()
                .eq(ScheduleEntity::getOncallId, oncallId)
                .orderByAsc(ScheduleEntity::getStartTimestamp));
    }

    @Transactional
    public List<OncallEntity> importLegacySchedules() {
        List<ScheduleEntity> legacy = scheduleMapper.selectList(new LambdaQueryWrapper<ScheduleEntity>()
                .isNull(ScheduleEntity::getOncallId));
        Map<String, List<ScheduleEntity>> grouped = legacy.stream()
                .collect(Collectors.groupingBy(this::legacyGroupKey, LinkedHashMap::new, Collectors.toList()));
        List<OncallEntity> imported = new ArrayList<>();
        for (List<ScheduleEntity> schedules : grouped.values()) {
            if (schedules.isEmpty()) {
                continue;
            }
            OncallEntity oncall = legacySnapshotOf(schedules.getFirst());
            oncallMapper.insert(oncall);
            for (ScheduleEntity schedule : schedules) {
                schedule.setOncallId(oncall.getId());
                scheduleMapper.updateById(schedule);
            }
            imported.add(oncall);
        }
        return imported;
    }

    private boolean canUpdate(OncallEntity oncall, Long actorId) {
        if (oncall == null || actorId == null) {
            return false;
        }
        if (Objects.equals(oncall.getCreator(), actorId)
                || oncall.getAdminIds() != null && oncall.getAdminIds().contains(actorId)) {
            return true;
        }
        return schedulesOf(oncall.getId()).stream()
                .anyMatch(schedule -> permissionService.canUpdateSchedule(schedule, actorId));
    }

    private void insertGeneratedSchedules(Long oncallId, CreateScheduleBatchRequest request) {
        List<ScheduleEntity> schedules = generator.generate(request);
        schedules.forEach(schedule -> {
            schedule.setOncallId(oncallId);
            scheduleMapper.insert(schedule);
        });
    }

    private OncallEntity snapshotOf(CreateScheduleBatchRequest request, boolean legacy) {
        FixedShift fixedShift = generator.fixedShiftOf(request);
        LocalDateTime now = LocalDateTime.now();
        OncallEntity oncall = new OncallEntity();
        oncall.setScheduleType(request.scheduleType());
        oncall.setShiftType(request.shiftType());
        oncall.setGroupId(request.groupId());
        oncall.setGroupCode(request.groupCode());
        oncall.setProductTreeLevel(request.productTreeLevel());
        oncall.setProductTreeCode(request.productTreeCode());
        oncall.setProductTreeName(request.productTreeName());
        oncall.setBusinessType(request.businessType());
        oncall.setName(request.name());
        oncall.setRemark(request.remark());
        oncall.setEnterpriseId(request.enterpriseId());
        oncall.setCreator(request.creator());
        oncall.setFixedShiftId(request.fixedShiftId());
        oncall.setFixedShiftName(fixedShift == null ? null : fixedShift.getShiftName());
        oncall.setDates(request.dates() == null ? List.of() : request.dates().stream().map(LocalDate::toString).toList());
        oncall.setFixedResponsibleMenJson(writeJson(request.fixedResponsibleMen()));
        oncall.setFlexDurationsJson(writeJson(request.flexDurations()));
        oncall.setAdminIds(request.adminIds() == null ? List.of() : request.adminIds());
        oncall.setAppIds(request.appIds() == null ? List.of() : request.appIds());
        oncall.setLegacyImported(legacy);
        oncall.setCreatedAt(now);
        oncall.setUpdatedAt(now);
        return oncall;
    }

    private OncallEntity legacySnapshotOf(ScheduleEntity schedule) {
        LocalDateTime now = LocalDateTime.now();
        OncallEntity oncall = new OncallEntity();
        oncall.setScheduleType(schedule.getScheduleType());
        oncall.setShiftType(schedule.getShiftType());
        oncall.setGroupId(schedule.getGroupId());
        oncall.setGroupCode(schedule.getGroupCode());
        oncall.setProductTreeLevel(schedule.getProductTreeLevel());
        oncall.setProductTreeCode(schedule.getProductTreeCode());
        oncall.setProductTreeName(schedule.getProductTreeName());
        oncall.setBusinessType(schedule.getBusinessType());
        oncall.setName("Legacy " + schedule.getBusinessType());
        oncall.setEnterpriseId(schedule.getEnterpriseId());
        oncall.setCreator(schedule.getCreator());
        oncall.setFixedShiftName(schedule.getShiftName());
        oncall.setDates(List.of());
        oncall.setAdminIds(schedule.getAdminIds());
        oncall.setAppIds(schedule.getAppIds());
        oncall.setLegacyImported(true);
        oncall.setCreatedAt(now);
        oncall.setUpdatedAt(now);
        return oncall;
    }

    private String legacyGroupKey(ScheduleEntity schedule) {
        StringJoiner joiner = new StringJoiner("|");
        joiner.add(String.valueOf(schedule.getScheduleType()));
        if (schedule.getScheduleType() == ScheduleType.GROUP) {
            joiner.add(String.valueOf(schedule.getGroupId()));
            joiner.add(String.valueOf(schedule.getGroupCode()));
        } else {
            joiner.add(String.valueOf(schedule.getProductTreeLevel()));
            joiner.add(String.valueOf(schedule.getProductTreeCode()));
            joiner.add(String.valueOf(schedule.getProductTreeName()));
        }
        joiner.add(String.valueOf(schedule.getBusinessType()));
        return joiner.toString();
    }

    private String writeJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("failed to serialize oncall snapshot", ex);
        }
    }
}
