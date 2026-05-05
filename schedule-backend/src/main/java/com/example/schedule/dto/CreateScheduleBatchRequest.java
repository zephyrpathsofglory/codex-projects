package com.example.schedule.dto;

import com.example.schedule.model.ScheduleType;
import com.example.schedule.model.ShiftType;

import java.time.LocalDate;
import java.util.List;

public record CreateScheduleBatchRequest(
        ScheduleType scheduleType,
        ShiftType shiftType,
        Long groupId,
        String groupCode,
        Integer productTreeLevel,
        List<String> productTreeCode,
        List<String> productTreeName,
        String businessType,
        String name,
        String remark,
        String enterpriseId,
        Long creator,
        Long fixedShiftId,
        List<LocalDate> dates,
        List<FixedPeriodResponsibleRequest> fixedResponsibleMen,
        List<FlexDurationRequest> flexDurations,
        List<Long> adminIds,
        List<Long> appIds
) {
    public static CreateScheduleBatchRequest fixed(
            ScheduleType scheduleType,
            Long groupId,
            String groupCode,
            Integer productTreeLevel,
            List<String> productTreeCode,
            List<String> productTreeName,
            String businessType,
            String name,
            String enterpriseId,
            Long creator,
            Long fixedShiftId,
            List<LocalDate> dates,
            List<FixedPeriodResponsibleRequest> fixedResponsibleMen,
            List<Long> adminIds
    ) {
        return new CreateScheduleBatchRequest(
                scheduleType,
                ShiftType.FIXED,
                groupId,
                groupCode,
                productTreeLevel,
                productTreeCode,
                productTreeName,
                businessType,
                name,
                null,
                enterpriseId,
                creator,
                fixedShiftId,
                dates,
                fixedResponsibleMen,
                null,
                adminIds,
                List.of()
        );
    }

    public static CreateScheduleBatchRequest flex(
            ScheduleType scheduleType,
            Long groupId,
            String groupCode,
            Integer productTreeLevel,
            List<String> productTreeCode,
            List<String> productTreeName,
            String businessType,
            String name,
            String enterpriseId,
            Long creator,
            List<FlexDurationRequest> flexDurations,
            List<Long> adminIds
    ) {
        return new CreateScheduleBatchRequest(
                scheduleType,
                ShiftType.FLEX,
                groupId,
                groupCode,
                productTreeLevel,
                productTreeCode,
                productTreeName,
                businessType,
                name,
                null,
                enterpriseId,
                creator,
                null,
                null,
                null,
                flexDurations,
                adminIds,
                List.of()
        );
    }
}
