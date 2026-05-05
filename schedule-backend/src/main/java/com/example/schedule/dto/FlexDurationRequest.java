package com.example.schedule.dto;

import java.time.LocalDateTime;

public record FlexDurationRequest(
        LocalDateTime startTimestamp,
        LocalDateTime endTimestamp,
        String periodName,
        Long firstResponsibleMan,
        Long secondResponsibleMan
) {
}
