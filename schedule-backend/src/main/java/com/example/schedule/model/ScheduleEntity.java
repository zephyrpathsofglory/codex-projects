package com.example.schedule.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.schedule.typehandler.LongListTypeHandler;
import com.example.schedule.typehandler.StringListTypeHandler;

import java.time.LocalDateTime;
import java.util.List;

@TableName(value = "schedules", autoResultMap = true)
public class ScheduleEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long oncallId;
    private LocalDateTime startTimestamp;
    private LocalDateTime endTimestamp;
    private ScheduleType scheduleType;
    private ShiftType shiftType;
    private String shiftName;
    private String periodName;
    private Long groupId;
    private String groupCode;
    private String businessType;
    private String name;
    private String remark;
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> appIds;
    private String enterpriseId;
    private Long firstResponsibleMan;
    private String firstManType;
    private Long secondResponsibleMan;
    private String secondManType;
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> adminIds;
    private Long creator;
    private Integer productTreeLevel;
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> productTreeCode;
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> productTreeName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOncallId() {
        return oncallId;
    }

    public void setOncallId(Long oncallId) {
        this.oncallId = oncallId;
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

    public String getShiftName() {
        return shiftName;
    }

    public void setShiftName(String shiftName) {
        this.shiftName = shiftName;
    }

    public String getPeriodName() {
        return periodName;
    }

    public void setPeriodName(String periodName) {
        this.periodName = periodName;
    }

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<Long> getAppIds() {
        return appIds;
    }

    public void setAppIds(List<Long> appIds) {
        this.appIds = appIds;
    }

    public String getEnterpriseId() {
        return enterpriseId;
    }

    public void setEnterpriseId(String enterpriseId) {
        this.enterpriseId = enterpriseId;
    }

    public Long getFirstResponsibleMan() {
        return firstResponsibleMan;
    }

    public void setFirstResponsibleMan(Long firstResponsibleMan) {
        this.firstResponsibleMan = firstResponsibleMan;
    }

    public String getFirstManType() {
        return firstManType;
    }

    public void setFirstManType(String firstManType) {
        this.firstManType = firstManType;
    }

    public Long getSecondResponsibleMan() {
        return secondResponsibleMan;
    }

    public void setSecondResponsibleMan(Long secondResponsibleMan) {
        this.secondResponsibleMan = secondResponsibleMan;
    }

    public String getSecondManType() {
        return secondManType;
    }

    public void setSecondManType(String secondManType) {
        this.secondManType = secondManType;
    }

    public List<Long> getAdminIds() {
        return adminIds;
    }

    public void setAdminIds(List<Long> adminIds) {
        this.adminIds = adminIds;
    }

    public Long getCreator() {
        return creator;
    }

    public void setCreator(Long creator) {
        this.creator = creator;
    }

    public Integer getProductTreeLevel() {
        return productTreeLevel;
    }

    public void setProductTreeLevel(Integer productTreeLevel) {
        this.productTreeLevel = productTreeLevel;
    }

    public List<String> getProductTreeCode() {
        return productTreeCode;
    }

    public void setProductTreeCode(List<String> productTreeCode) {
        this.productTreeCode = productTreeCode;
    }

    public List<String> getProductTreeName() {
        return productTreeName;
    }

    public void setProductTreeName(List<String> productTreeName) {
        this.productTreeName = productTreeName;
    }
}
