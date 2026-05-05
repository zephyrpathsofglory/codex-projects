package com.example.schedule.controller;

import com.example.schedule.dto.FixedShiftRequest;
import com.example.schedule.model.FixedShift;
import com.example.schedule.model.FixedShiftPeriod;
import com.example.schedule.service.FixedShiftService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/fixed-shifts")
public class FixedShiftController {
    private final FixedShiftService fixedShiftService;

    public FixedShiftController(FixedShiftService fixedShiftService) {
        this.fixedShiftService = fixedShiftService;
    }

    @PostMapping
    public FixedShift create(@RequestBody FixedShiftRequest request) {
        return fixedShiftService.create(request);
    }

    @GetMapping("/{id}")
    public FixedShift get(@PathVariable Long id) {
        return fixedShiftService.get(id);
    }

    @GetMapping("/{id}/periods")
    public List<FixedShiftPeriod> periods(@PathVariable Long id) {
        return fixedShiftService.periodsOf(id);
    }
}
