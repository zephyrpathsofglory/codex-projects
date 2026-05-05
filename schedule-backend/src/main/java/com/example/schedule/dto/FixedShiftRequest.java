package com.example.schedule.dto;

import java.util.List;

public record FixedShiftRequest(String shiftName, String remark, List<FixedShiftPeriodRequest> periods) {
}
