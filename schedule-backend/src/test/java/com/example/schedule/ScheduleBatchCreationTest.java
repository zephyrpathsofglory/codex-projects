package com.example.schedule;

import com.example.schedule.dto.CreateScheduleBatchRequest;
import com.example.schedule.dto.FlexDurationRequest;
import com.example.schedule.dto.FixedPeriodResponsibleRequest;
import com.example.schedule.dto.FixedShiftPeriodRequest;
import com.example.schedule.dto.FixedShiftRequest;
import com.example.schedule.mapper.FixedShiftMapper;
import com.example.schedule.mapper.GroupMapper;
import com.example.schedule.mapper.ScheduleMapper;
import com.example.schedule.model.GroupEntity;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.model.ScheduleType;
import com.example.schedule.model.ShiftType;
import com.example.schedule.service.FixedShiftService;
import com.example.schedule.service.ScheduleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class ScheduleBatchCreationTest {
    @Autowired
    FixedShiftService fixedShiftService;

    @Autowired
    ScheduleService scheduleService;

    @Autowired
    FixedShiftMapper fixedShiftMapper;

    @Autowired
    GroupMapper groupMapper;

    @Autowired
    ScheduleMapper scheduleMapper;

    @Test
    void rejectsOverlappingFixedShiftPeriods() {
        FixedShiftRequest request = new FixedShiftRequest(
                "Support",
                "overlap",
                List.of(
                        new FixedShiftPeriodRequest("Morning", LocalTime.of(9, 0), LocalTime.of(12, 0)),
                        new FixedShiftPeriodRequest("Noon", LocalTime.of(11, 30), LocalTime.of(13, 0))
                )
        );

        assertThatThrownBy(() -> fixedShiftService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("overlap");
    }

    @Test
    void fixedBatchCreatesOneSchedulePerDateAndPeriod() {
        GroupEntity group = new GroupEntity();
        group.setName("Core");
        group.setGroupCode("CORE");
        group.setGroupOwner(1L);
        group.setMemberIds(List.of(2L));
        groupMapper.insert(group);

        Long shiftId = fixedShiftService.create(new FixedShiftRequest(
                "Support",
                "weekday",
                List.of(
                        new FixedShiftPeriodRequest("AM", LocalTime.of(9, 0), LocalTime.of(12, 0)),
                        new FixedShiftPeriodRequest("PM", LocalTime.of(13, 0), LocalTime.of(18, 0))
                )
        )).getId();

        CreateScheduleBatchRequest request = CreateScheduleBatchRequest.fixed(
                ScheduleType.GROUP,
                group.getId(),
                "CORE",
                null,
                null,
                null,
                "ops",
                "batch",
                "enterprise-1",
                1L,
                shiftId,
                List.of(LocalDate.of(2026, 4, 26), LocalDate.of(2026, 5, 2)),
                List.of(
                        new FixedPeriodResponsibleRequest("AM", 10L, 11L),
                        new FixedPeriodResponsibleRequest("PM", 12L, 13L)
                ),
                List.of(99L)
        );

        List<ScheduleEntity> created = scheduleService.createBatch(request);

        assertThat(created).hasSize(4);
        assertThat(created).extracting(ScheduleEntity::getPeriodName)
                .containsExactlyInAnyOrder("AM", "AM", "PM", "PM");
        assertThat(created).extracting(ScheduleEntity::getCreator).containsOnly(1L);
        assertThat(created).extracting(ScheduleEntity::getId)
                .allSatisfy(id -> assertThat(scheduleMapper.selectById(id)).isNotNull());
    }

    @Test
    void flexBatchCreatesExplicitDurationsForProductTarget() {
        CreateScheduleBatchRequest request = CreateScheduleBatchRequest.flex(
                ScheduleType.PRODUCT,
                null,
                null,
                3,
                List.of("PT-1"),
                List.of("Product Tree"),
                "product",
                "flex",
                "enterprise-1",
                7L,
                List.of(
                        new FlexDurationRequest(
                                LocalDateTime.of(2026, 5, 6, 9, 0),
                                LocalDateTime.of(2026, 5, 6, 11, 0),
                                "Triage",
                                8L,
                                9L)
                ),
                List.of(10L)
        );

        List<ScheduleEntity> created = scheduleService.createBatch(request);

        assertThat(created).hasSize(1);
        assertThat(created.getFirst().getShiftType()).isEqualTo(ShiftType.FLEX);
        assertThat(created.getFirst().getProductTreeCode()).containsExactly("PT-1");
        assertThat(created.getFirst().getFirstResponsibleMan()).isEqualTo(8L);
    }
}
