package com.example.schedule.controller;

import com.example.schedule.api.ForbiddenException;
import com.example.schedule.dto.GroupDetailResponse;
import com.example.schedule.model.GroupEntity;
import com.example.schedule.service.GroupService;
import com.example.schedule.service.PermissionService;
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
@RequestMapping("/groups")
public class GroupController {
    private final GroupService groupService;
    private final PermissionService permissionService;

    public GroupController(GroupService groupService, PermissionService permissionService) {
        this.groupService = groupService;
        this.permissionService = permissionService;
    }

    @PostMapping
    public GroupEntity create(@RequestBody GroupEntity group) {
        return groupService.create(group);
    }

    @GetMapping("/{id}")
    public GroupEntity get(@PathVariable Long id) {
        return groupService.get(id);
    }

    @GetMapping
    public List<GroupEntity> list() {
        return groupService.list();
    }

    @GetMapping("/details")
    public List<GroupDetailResponse> details() {
        return groupService.listDetails();
    }

    @PutMapping("/{id}")
    public GroupEntity update(@PathVariable Long id, @RequestHeader("X-User-Id") Long actorId, @RequestBody GroupEntity group) {
        GroupEntity existing = groupService.get(id);
        if (!permissionService.canUpdateGroup(existing, actorId)) {
            throw new ForbiddenException("actor cannot update group");
        }
        return groupService.update(id, group);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, @RequestHeader("X-User-Id") Long actorId) {
        GroupEntity existing = groupService.get(id);
        if (!permissionService.canUpdateGroup(existing, actorId)) {
            throw new ForbiddenException("actor cannot delete group");
        }
        groupService.delete(id);
    }
}
