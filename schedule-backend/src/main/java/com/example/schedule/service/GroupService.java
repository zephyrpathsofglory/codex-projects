package com.example.schedule.service;

import com.example.schedule.dto.GroupDetailResponse;
import com.example.schedule.mapper.GroupMapper;
import com.example.schedule.model.GroupEntity;
import com.example.schedule.model.UserEntity;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroupService {
    private final GroupMapper groupMapper;

    public GroupService(GroupMapper groupMapper) {
        this.groupMapper = groupMapper;
    }

    public GroupEntity create(GroupEntity group) {
        groupMapper.insert(group);
        return group;
    }

    public GroupEntity get(Long id) {
        return groupMapper.selectById(id);
    }

    public List<GroupEntity> list() {
        return groupMapper.selectList(null);
    }

    public GroupEntity update(Long id, GroupEntity group) {
        group.setId(id);
        groupMapper.updateById(group);
        return groupMapper.selectById(id);
    }

    public void delete(Long id) {
        groupMapper.deleteById(id);
    }

    public List<GroupDetailResponse> listDetails() {
        return groupMapper.selectJoinList(GroupDetailResponse.class,
                new MPJLambdaWrapper<GroupEntity>()
                        .selectAll(GroupEntity.class)
                        .selectAs(UserEntity::getAccount, GroupDetailResponse::getOwnerAccount)
                        .leftJoin(UserEntity.class, UserEntity::getId, GroupEntity::getGroupOwner));
    }
}
