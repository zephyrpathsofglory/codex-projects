package com.example.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.schedule.dto.CreateScheduleBatchRequest;
import com.example.schedule.dto.FixedPeriodResponsibleRequest;
import com.example.schedule.dto.FixedShiftPeriodRequest;
import com.example.schedule.dto.FixedShiftRequest;
import com.example.schedule.dto.FlexDurationRequest;
import com.example.schedule.mapper.GroupMapper;
import com.example.schedule.mapper.OncallMapper;
import com.example.schedule.mapper.ScheduleMapper;
import com.example.schedule.model.GroupEntity;
import com.example.schedule.model.OncallEntity;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.model.ScheduleType;
import com.example.schedule.model.ShiftType;
import com.example.schedule.service.FixedShiftService;
import com.example.schedule.service.OncallService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class OncallServiceTest {
    @Autowired
    OncallService oncallService;

    @Autowired
    FixedShiftService fixedShiftService;

    @Autowired
    GroupMapper groupMapper;

    @Autowired
    ScheduleMapper scheduleMapper;

    @Autowired
    OncallMapper oncallMapper;

    @Test
    void createsOncallAndChildSchedulesForFixedShift() {
        GroupEntity group = group("CORE", 1L);
        groupMapper.insert(group);
        Long shiftId = fixedShiftService.create(new FixedShiftRequest(
                "DayShift",
                "full day",
                List.of(
                        new FixedShiftPeriodRequest("AM", LocalTime.of(0, 0), LocalTime.of(12, 0)),
                        new FixedShiftPeriodRequest("PM", LocalTime.of(12, 0), LocalTime.MIDNIGHT)
                )
        )).getId();

        OncallEntity oncall = oncallService.create(fixedRequest(group, shiftId,
                List.of(LocalDate.of(2026, 5, 30), LocalDate.of(2026, 6, 1))));

        List<ScheduleEntity> schedules = oncallService.schedulesOf(oncall.getId());

        assertThat(oncall.getId()).isNotNull();
        assertThat(oncall.getFixedShiftName()).isEqualTo("DayShift");
        assertThat(schedules).hasSize(4);
        assertThat(schedules).extracting(ScheduleEntity::getOncallId).containsOnly(oncall.getId());
        assertThat(schedules).anySatisfy(schedule -> {
            assertThat(schedule.getPeriodName()).isEqualTo("PM");
            assertThat(schedule.getStartTimestamp()).isEqualTo(LocalDateTime.of(2026, 5, 30, 12, 0));
            assertThat(schedule.getEndTimestamp()).isEqualTo(LocalDateTime.of(2026, 5, 31, 0, 0));
        });
    }

    @Test
    void updatingOncallReplacesGeneratedSchedules() {
        GroupEntity group = group("CORE-EDIT", 1L);
        groupMapper.insert(group);
        Long shiftId = fixedShiftService.create(new FixedShiftRequest(
                "DayShift",
                null,
                List.of(
                        new FixedShiftPeriodRequest("AM", LocalTime.of(0, 0), LocalTime.of(12, 0)),
                        new FixedShiftPeriodRequest("PM", LocalTime.of(12, 0), LocalTime.MIDNIGHT)
                )
        )).getId();
        OncallEntity oncall = oncallService.create(fixedRequest(group, shiftId,
                List.of(LocalDate.of(2026, 5, 30), LocalDate.of(2026, 6, 1))));

        OncallEntity updated = oncallService.update(oncall.getId(), 1L, fixedRequest(group, shiftId,
                List.of(LocalDate.of(2026, 5, 29), LocalDate.of(2026, 6, 2))));

        List<ScheduleEntity> schedules = oncallService.schedulesOf(updated.getId());

        assertThat(schedules).hasSize(4);
        assertThat(schedules).extracting(ScheduleEntity::getStartTimestamp)
                .contains(LocalDateTime.of(2026, 5, 29, 0, 0), LocalDateTime.of(2026, 6, 2, 0, 0))
                .doesNotContain(LocalDateTime.of(2026, 5, 30, 0, 0), LocalDateTime.of(2026, 6, 1, 0, 0));
        assertThat(scheduleMapper.selectList(new LambdaQueryWrapper<ScheduleEntity>()
                .eq(ScheduleEntity::getOncallId, oncall.getId()))).hasSize(4);
    }

    @Test
    void importsLegacySchedulesGroupedByTargetAndBusinessType() {
        ScheduleEntity groupOps = legacyGroupSchedule(10L, "OPS", "ops", "ops-a");
        ScheduleEntity groupOpsSecond = legacyGroupSchedule(10L, "OPS", "ops", "ops-b");
        ScheduleEntity groupDev = legacyGroupSchedule(10L, "OPS", "dev", "dev-a");
        ScheduleEntity productOps = legacyProductSchedule("P1", "ops", "product-a");
        scheduleMapper.insert(groupOps);
        scheduleMapper.insert(groupOpsSecond);
        scheduleMapper.insert(groupDev);
        scheduleMapper.insert(productOps);

        List<OncallEntity> imported = oncallService.importLegacySchedules();

        assertThat(imported).hasSize(3);
        assertThat(imported).extracting(OncallEntity::getLegacyImported).containsOnly(true);
        assertThat(oncallMapper.selectList(null)).hasSize(3);
        assertThat(scheduleMapper.selectById(groupOps.getId()).getOncallId())
                .isEqualTo(scheduleMapper.selectById(groupOpsSecond.getId()).getOncallId());
        assertThat(scheduleMapper.selectById(groupOps.getId()).getOncallId())
                .isNotEqualTo(scheduleMapper.selectById(groupDev.getId()).getOncallId());
        assertThat(scheduleMapper.selectById(productOps.getId()).getOncallId()).isNotNull();
    }

    private GroupEntity group(String code, Long owner) {
        GroupEntity group = new GroupEntity();
        group.setName(code);
        group.setGroupCode(code);
        group.setGroupOwner(owner);
        group.setMemberIds(List.of(2L));
        return group;
    }

    private CreateScheduleBatchRequest fixedRequest(GroupEntity group, Long shiftId, List<LocalDate> dates) {
        return CreateScheduleBatchRequest.fixed(
                ScheduleType.GROUP,
                group.getId(),
                group.getGroupCode(),
                null,
                null,
                null,
                "ops",
                "oncall",
                "enterprise-1",
                1L,
                shiftId,
                dates,
                List.of(
                        new FixedPeriodResponsibleRequest("AM", 10L, 11L),
                        new FixedPeriodResponsibleRequest("PM", 12L, 13L)
                ),
                List.of(99L)
        );
    }

    private ScheduleEntity legacyGroupSchedule(Long groupId, String groupCode, String businessType, String name) {
        ScheduleEntity schedule = baseLegacySchedule(businessType, name);
        schedule.setScheduleType(ScheduleType.GROUP);
        schedule.setGroupId(groupId);
        schedule.setGroupCode(groupCode);
        return schedule;
    }

    private ScheduleEntity legacyProductSchedule(String productCode, String businessType, String name) {
        ScheduleEntity schedule = baseLegacySchedule(businessType, name);
        schedule.setScheduleType(ScheduleType.PRODUCT);
        schedule.setProductTreeLevel(2);
        schedule.setProductTreeCode(List.of(productCode));
        schedule.setProductTreeName(List.of("Product " + productCode));
        return schedule;
    }

    private ScheduleEntity baseLegacySchedule(String businessType, String name) {
        ScheduleEntity schedule = new ScheduleEntity();
        schedule.setShiftType(ShiftType.FLEX);
        schedule.setStartTimestamp(LocalDateTime.of(2026, 5, 6, 9, 0));
        schedule.setEndTimestamp(LocalDateTime.of(2026, 5, 6, 10, 0));
        schedule.setBusinessType(businessType);
        schedule.setName(name);
        schedule.setEnterpriseId("ent");
        schedule.setCreator(1L);
        schedule.setFirstResponsibleMan(2L);
        schedule.setAdminIds(List.of(3L));
        return schedule;
    }
}
