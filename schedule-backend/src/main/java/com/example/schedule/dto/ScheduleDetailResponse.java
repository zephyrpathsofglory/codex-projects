package com.example.schedule.dto;

import com.example.schedule.model.ScheduleType;
import com.example.schedule.model.ShiftType;

import java.time.LocalDateTime;

public class ScheduleDetailResponse {
    private Long id;
    private LocalDateTime startTimestamp;
    private LocalDateTime endTimestamp;
    private ScheduleType scheduleType;
    private ShiftType shiftType;
    private String groupCode;
    private String groupName;
    private Long firstResponsibleMan;
    private String firstResponsibleAccount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getStartTimestamp() {
        return startTimestamp;
    }

    public void setStartTimestamp(LocalDateTime startTimestamp) {
        this.startTimestamp = startTimestamp;
    }

    public LocalDateTime getEndTimestamp() {
        return endTimestamp;
    }

    public void setEndTimestamp(LocalDateTime endTimestamp) {
        this.endTimestamp = endTimestamp;
    }

    public ScheduleType getScheduleType() {
        return scheduleType;
    }

    public void setScheduleType(ScheduleType scheduleType) {
        this.scheduleType = scheduleType;
    }

    public ShiftType getShiftType() {
        return shiftType;
    }

    public void setShiftType(ShiftType shiftType) {
        this.shiftType = shiftType;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Long getFirstResponsibleMan() {
        return firstResponsibleMan;
    }

    public void setFirstResponsibleMan(Long firstResponsibleMan) {
        this.firstResponsibleMan = firstResponsibleMan;
    }

    public String getFirstResponsibleAccount() {
        return firstResponsibleAccount;
    }

    public void setFirstResponsibleAccount(String firstResponsibleAccount) {
        this.firstResponsibleAccount = firstResponsibleAccount;
    }
}
