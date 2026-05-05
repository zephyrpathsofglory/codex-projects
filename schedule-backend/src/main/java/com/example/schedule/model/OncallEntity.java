package com.example.schedule.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.schedule.typehandler.LongListTypeHandler;
import com.example.schedule.typehandler.StringListTypeHandler;

import java.time.LocalDateTime;
import java.util.List;

@TableName(value = "oncalls", autoResultMap = true)
public class OncallEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private ScheduleType scheduleType;
    private ShiftType shiftType;
    private Long groupId;
    private String groupCode;
    private Integer productTreeLevel;
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> productTreeCode;
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> productTreeName;
    private String businessType;
    private String name;
    private String remark;
    private String enterpriseId;
    private Long creator;
    private Long fixedShiftId;
    private String fixedShiftName;
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> dates;
    private String fixedResponsibleMenJson;
    private String flexDurationsJson;
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> adminIds;
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> appIds;
    private Boolean legacyImported;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getEnterpriseId() {
        return enterpriseId;
    }

    public void setEnterpriseId(String enterpriseId) {
        this.enterpriseId = enterpriseId;
    }

    public Long getCreator() {
        return creator;
    }

    public void setCreator(Long creator) {
        this.creator = creator;
    }

    public Long getFixedShiftId() {
        return fixedShiftId;
    }

    public void setFixedShiftId(Long fixedShiftId) {
        this.fixedShiftId = fixedShiftId;
    }

    public String getFixedShiftName() {
        return fixedShiftName;
    }

    public void setFixedShiftName(String fixedShiftName) {
        this.fixedShiftName = fixedShiftName;
    }

    public List<String> getDates() {
        return dates;
    }

    public void setDates(List<String> dates) {
        this.dates = dates;
    }

    public String getFixedResponsibleMenJson() {
        return fixedResponsibleMenJson;
    }

    public void setFixedResponsibleMenJson(String fixedResponsibleMenJson) {
        this.fixedResponsibleMenJson = fixedResponsibleMenJson;
    }

    public String getFlexDurationsJson() {
        return flexDurationsJson;
    }

    public void setFlexDurationsJson(String flexDurationsJson) {
        this.flexDurationsJson = flexDurationsJson;
    }

    public List<Long> getAdminIds() {
        return adminIds;
    }

    public void setAdminIds(List<Long> adminIds) {
        this.adminIds = adminIds;
    }

    public List<Long> getAppIds() {
        return appIds;
    }

    public void setAppIds(List<Long> appIds) {
        this.appIds = appIds;
    }

    public Boolean getLegacyImported() {
        return legacyImported;
    }

    public void setLegacyImported(Boolean legacyImported) {
        this.legacyImported = legacyImported;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
