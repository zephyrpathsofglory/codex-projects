package com.example.schedule.dto;

import java.time.LocalTime;

public record FixedShiftPeriodRequest(String periodName, LocalTime startTime, LocalTime endTime) {
}
