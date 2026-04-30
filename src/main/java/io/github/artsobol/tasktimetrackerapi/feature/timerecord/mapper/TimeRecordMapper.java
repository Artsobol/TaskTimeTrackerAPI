package io.github.artsobol.tasktimetrackerapi.feature.timerecord.mapper;

import io.github.artsobol.tasktimetrackerapi.config.persistance.MapStructConfig;
import io.github.artsobol.tasktimetrackerapi.feature.task.mapper.TaskMapper;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.response.TimeRecordResponse;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.entity.TimeRecord;
import io.github.artsobol.tasktimetrackerapi.feature.user.mapper.UserMapper;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class, uses = {UserMapper.class, TaskMapper.class})
public interface TimeRecordMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "user")
    @Mapping(target = "task")
    @Mapping(target = "description")
    @Mapping(target = "startTime")
    @Mapping(target = "endTime")
    @Mapping(target = "createdAt")
    TimeRecordResponse toResponse(TimeRecord entity);
}
