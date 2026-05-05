package com.example.schedule.controller;

import com.example.schedule.api.ForbiddenException;
import com.example.schedule.dto.CreateScheduleBatchRequest;
import com.example.schedule.dto.ScheduleDetailResponse;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.service.PermissionService;
import com.example.schedule.service.ScheduleService;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/schedules")
public class ScheduleController {
    private final ScheduleService scheduleService;
    private final PermissionService permissionService;

    public ScheduleController(ScheduleService scheduleService, PermissionService permissionService) {
        this.scheduleService = scheduleService;
        this.permissionService = permissionService;
    }

    @PostMapping("/batch")
    public List<ScheduleEntity> createBatch(@RequestBody CreateScheduleBatchRequest request) {
        return scheduleService.createBatch(request);
    }

    @GetMapping("/{id}")
    public ScheduleEntity get(@PathVariable Long id) {
        return scheduleService.get(id);
    }

    @GetMapping
    public List<ScheduleEntity> list() {
        return scheduleService.list();
    }

    @GetMapping("/details")
    public List<ScheduleDetailResponse> details() {
        return scheduleService.listDetails();
    }

    @PutMapping("/{id}")
    public ScheduleEntity update(@PathVariable Long id, @RequestHeader("X-User-Id") Long actorId, @RequestBody ScheduleEntity schedule) {
        ScheduleEntity existing = scheduleService.get(id);
        if (!permissionService.canUpdateSchedule(existing, actorId)) {
            throw new ForbiddenException("actor cannot update schedule");
        }
        return scheduleService.update(id, schedule);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, @RequestHeader("X-User-Id") Long actorId) {
        ScheduleEntity existing = scheduleService.get(id);
        if (!permissionService.canUpdateSchedule(existing, actorId)) {
            throw new ForbiddenException("actor cannot delete schedule");
        }
        scheduleService.delete(id);
    }
}
