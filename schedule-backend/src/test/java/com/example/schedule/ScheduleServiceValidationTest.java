package com.example.schedule;

import com.example.schedule.dto.CreateScheduleBatchRequest;
import com.example.schedule.dto.FlexDurationRequest;
import com.example.schedule.mapper.ScheduleMapper;
import com.example.schedule.model.ScheduleType;
import com.example.schedule.service.FixedShiftService;
import com.example.schedule.service.OncallScheduleGenerator;
import com.example.schedule.service.ScheduleService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class ScheduleServiceValidationTest {
    private final ScheduleService scheduleService = new ScheduleService(
            mock(ScheduleMapper.class),
            new OncallScheduleGenerator(mock(FixedShiftService.class))
    );

    @Test
    void rejectsGroupTargetWithoutGroupIdAndCode() {
        CreateScheduleBatchRequest request = CreateScheduleBatchRequest.flex(
                ScheduleType.GROUP,
                null,
                null,
                null,
                null,
                null,
                "ops",
                "bad",
                "ent",
                1L,
                List.of(new FlexDurationRequest(
                        LocalDateTime.of(2026, 5, 1, 9, 0),
                        LocalDateTime.of(2026, 5, 1, 10, 0),
                        "A",
                        2L,
                        3L)),
                List.of()
        );

        assertThatThrownBy(() -> scheduleService.createBatch(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("groupId");
    }

    @Test
    void rejectsFlexDurationWithInvalidTimeRange() {
        CreateScheduleBatchRequest request = CreateScheduleBatchRequest.flex(
                ScheduleType.PRODUCT,
                null,
                null,
                1,
                List.of("P"),
                List.of("Product"),
                "product",
                "bad",
                "ent",
                1L,
                List.of(new FlexDurationRequest(
                        LocalDateTime.of(2026, 5, 1, 10, 0),
                        LocalDateTime.of(2026, 5, 1, 9, 0),
                        "A",
                        2L,
                        3L)),
                List.of()
        );

        assertThatThrownBy(() -> scheduleService.createBatch(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("start");
    }
}
