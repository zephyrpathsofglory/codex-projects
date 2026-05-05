package com.example.schedule.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.schedule.dto.FixedShiftPeriodRequest;
import com.example.schedule.dto.FixedShiftRequest;
import com.example.schedule.mapper.FixedShiftMapper;
import com.example.schedule.mapper.FixedShiftPeriodMapper;
import com.example.schedule.model.FixedShift;
import com.example.schedule.model.FixedShiftPeriod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class FixedShiftService {
    private final FixedShiftMapper fixedShiftMapper;
    private final FixedShiftPeriodMapper periodMapper;

    public FixedShiftService(FixedShiftMapper fixedShiftMapper, FixedShiftPeriodMapper periodMapper) {
        this.fixedShiftMapper = fixedShiftMapper;
        this.periodMapper = periodMapper;
    }

    @Transactional
    public FixedShift create(FixedShiftRequest request) {
        validatePeriods(request.periods());
        FixedShift shift = new FixedShift();
        shift.setShiftName(request.shiftName());
        shift.setRemark(request.remark());
        fixedShiftMapper.insert(shift);

        for (FixedShiftPeriodRequest periodRequest : request.periods()) {
            FixedShiftPeriod period = new FixedShiftPeriod();
            period.setFixedShiftId(shift.getId());
            period.setPeriodName(periodRequest.periodName());
            period.setStartTime(periodRequest.startTime());
            period.setEndTime(periodRequest.endTime());
            periodMapper.insert(period);
        }
        return shift;
    }

    public FixedShift get(Long id) {
        return fixedShiftMapper.selectById(id);
    }

    public List<FixedShiftPeriod> periodsOf(Long fixedShiftId) {
        return periodMapper.selectList(new LambdaQueryWrapper<FixedShiftPeriod>()
                .eq(FixedShiftPeriod::getFixedShiftId, fixedShiftId)
                .orderByAsc(FixedShiftPeriod::getStartTime));
    }

    private void validatePeriods(List<FixedShiftPeriodRequest> periods) {
        if (periods == null || periods.isEmpty()) {
            throw new IllegalArgumentException("fixed shift needs at least one period");
        }
        List<FixedShiftPeriodRequest> sorted = periods.stream()
                .sorted(Comparator.comparing(FixedShiftPeriodRequest::startTime))
                .toList();
        for (int i = 0; i < sorted.size(); i++) {
            FixedShiftPeriodRequest current = sorted.get(i);
            if (current.startTime() == null || current.endTime() == null || !isValidPeriod(current)) {
                throw new IllegalArgumentException("period startTime must be before endTime");
            }
            if (i > 0 && effectiveEndMinutes(sorted.get(i - 1)) > toMinutes(current.startTime())) {
                throw new IllegalArgumentException("fixed shift periods overlap");
            }
        }
    }

    private boolean isValidPeriod(FixedShiftPeriodRequest period) {
        return period.startTime().isBefore(period.endTime())
                || period.endTime().equals(java.time.LocalTime.MIDNIGHT)
                && !period.startTime().equals(java.time.LocalTime.MIDNIGHT);
    }

    private int effectiveEndMinutes(FixedShiftPeriodRequest period) {
        if (period.endTime().equals(java.time.LocalTime.MIDNIGHT)
                && !period.startTime().equals(java.time.LocalTime.MIDNIGHT)) {
            return 24 * 60;
        }
        return toMinutes(period.endTime());
    }

    private int toMinutes(java.time.LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }
}
