package com.example.schedule.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.schedule.typehandler.LongListTypeHandler;
import com.example.schedule.typehandler.StringListTypeHandler;

import java.util.List;

@TableName(value = "groups", autoResultMap = true)
public class GroupEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String nameEn;
    private String groupCode;
    private Long groupOwner;
    private String groupType;
    private String businessType;
    private String businessSubType;
    private String description;
    private String remark;
    private String enterpriseId;
    private Integer productTreeLevel;
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> productTreeCode;
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> productTreeName;
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> memberIds;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode;
    }

    public Long getGroupOwner() {
        return groupOwner;
    }

    public void setGroupOwner(Long groupOwner) {
        this.groupOwner = groupOwner;
    }

    public String getGroupType() {
        return groupType;
    }

    public void setGroupType(String groupType) {
        this.groupType = groupType;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getBusinessSubType() {
        return businessSubType;
    }

    public void setBusinessSubType(String businessSubType) {
        this.businessSubType = businessSubType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}
