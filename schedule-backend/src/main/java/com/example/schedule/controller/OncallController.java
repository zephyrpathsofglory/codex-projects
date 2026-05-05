package com.example.schedule.controller;

import com.example.schedule.dto.CreateScheduleBatchRequest;
import com.example.schedule.model.OncallEntity;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.service.OncallService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/oncalls")
public class OncallController {
    private final OncallService oncallService;

    public OncallController(OncallService oncallService) {
        this.oncallService = oncallService;
    }

    @PostMapping
    public OncallEntity create(@RequestBody CreateScheduleBatchRequest request) {
        return oncallService.create(request);
    }

    @PutMapping("/{id}")
    public OncallEntity update(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long actorId,
            @RequestBody CreateScheduleBatchRequest request
    ) {
        return oncallService.update(id, actorId, request);
    }

    @GetMapping
    public List<OncallEntity> list() {
        return oncallService.list();
    }

    @GetMapping("/{id}")
    public OncallEntity get(@PathVariable Long id) {
        return oncallService.get(id);
    }

    @GetMapping("/{id}/schedules")
    public List<ScheduleEntity> schedules(@PathVariable Long id) {
        return oncallService.schedulesOf(id);
    }

    @PostMapping("/import-legacy")
    public List<OncallEntity> importLegacy() {
        return oncallService.importLegacySchedules();
    }
}
