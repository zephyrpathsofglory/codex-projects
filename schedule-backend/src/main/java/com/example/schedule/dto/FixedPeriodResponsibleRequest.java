package com.example.schedule.dto;

public record FixedPeriodResponsibleRequest(
        String periodName,
        Long firstResponsibleMan,
        Long secondResponsibleMan
) {
}
