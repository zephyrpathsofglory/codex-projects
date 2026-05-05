package com.example.schedule;

import com.example.schedule.model.GroupEntity;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.service.PermissionService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PermissionServiceTest {
    private final PermissionService permissionService = new PermissionService();

    @Test
    void groupCanBeChangedByOwnerOrMember() {
        GroupEntity group = new GroupEntity();
        group.setGroupOwner(1L);
        group.setMemberIds(List.of(2L, 3L));

        assertThat(permissionService.canUpdateGroup(group, 1L)).isTrue();
        assertThat(permissionService.canUpdateGroup(group, 2L)).isTrue();
        assertThat(permissionService.canUpdateGroup(group, 4L)).isFalse();
    }

    @Test
    void scheduleCanBeChangedByResponsibleCreatorOrAdmin() {
        ScheduleEntity schedule = new ScheduleEntity();
        schedule.setCreator(1L);
        schedule.setFirstResponsibleMan(2L);
        schedule.setSecondResponsibleMan(3L);
        schedule.setAdminIds(List.of(4L, 5L));

        assertThat(permissionService.canUpdateSchedule(schedule, 1L)).isTrue();
        assertThat(permissionService.canUpdateSchedule(schedule, 2L)).isTrue();
        assertThat(permissionService.canUpdateSchedule(schedule, 3L)).isTrue();
        assertThat(permissionService.canUpdateSchedule(schedule, 4L)).isTrue();
        assertThat(permissionService.canUpdateSchedule(schedule, 6L)).isFalse();
    }
}
