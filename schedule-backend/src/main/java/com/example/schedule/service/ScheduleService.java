package com.example.schedule.service;

import com.example.schedule.dto.CreateScheduleBatchRequest;
import com.example.schedule.dto.ScheduleDetailResponse;
import com.example.schedule.mapper.ScheduleMapper;
import com.example.schedule.model.GroupEntity;
import com.example.schedule.model.ScheduleEntity;
import com.example.schedule.model.UserEntity;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScheduleService {
    private final ScheduleMapper scheduleMapper;
    private final OncallScheduleGenerator generator;

    public ScheduleService(ScheduleMapper scheduleMapper, OncallScheduleGenerator generator) {
        this.scheduleMapper = scheduleMapper;
        this.generator = generator;
    }

    @Transactional
    public List<ScheduleEntity> createBatch(CreateScheduleBatchRequest request) {
        List<ScheduleEntity> schedules = generator.generate(request);
        schedules.forEach(scheduleMapper::insert);
        return schedules;
    }

    public ScheduleEntity get(Long id) {
        return scheduleMapper.selectById(id);
    }

    public List<ScheduleEntity> list() {
        return scheduleMapper.selectList(null);
    }

    public ScheduleEntity update(Long id, ScheduleEntity update) {
        update.setId(id);
        scheduleMapper.updateById(update);
        return scheduleMapper.selectById(id);
    }

    public void delete(Long id) {
        scheduleMapper.deleteById(id);
    }

    public List<ScheduleDetailResponse> listDetails() {
        return scheduleMapper.selectJoinList(ScheduleDetailResponse.class,
                new MPJLambdaWrapper<ScheduleEntity>()
                        .selectAll(ScheduleEntity.class)
                        .selectAs(GroupEntity::getName, ScheduleDetailResponse::getGroupName)
                        .selectAs(UserEntity::getAccount, ScheduleDetailResponse::getFirstResponsibleAccount)
                        .leftJoin(GroupEntity.class, GroupEntity::getId, ScheduleEntity::getGroupId)
                        .leftJoin(UserEntity.class, UserEntity::getId, ScheduleEntity::getFirstResponsibleMan));
    }
}
