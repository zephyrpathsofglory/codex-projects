package com.example.schedule.service;

import com.example.schedule.model.GroupEntity;
import com.example.schedule.model.ScheduleEntity;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class PermissionService {
    public boolean canUpdateGroup(GroupEntity group, Long actorId) {
        if (group == null || actorId == null) {
            return false;
        }
        return Objects.equals(group.getGroupOwner(), actorId)
                || group.getMemberIds() != null && group.getMemberIds().contains(actorId);
    }

    public boolean canUpdateSchedule(ScheduleEntity schedule, Long actorId) {
        if (schedule == null || actorId == null) {
            return false;
        }
        return Objects.equals(schedule.getCreator(), actorId)
                || Objects.equals(schedule.getFirstResponsibleMan(), actorId)
                || Objects.equals(schedule.getSecondResponsibleMan(), actorId)
                || schedule.getAdminIds() != null && schedule.getAdminIds().contains(actorId);
    }
}
