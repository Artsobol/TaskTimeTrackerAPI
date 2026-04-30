package io.github.artsobol.tasktimetrackerapi.feature.task.mapper;

import io.github.artsobol.tasktimetrackerapi.config.persistance.MapStructConfig;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.response.TaskResponse;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapStructConfig.class)
public interface TaskMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id")
    @Mapping(target = "title")
    @Mapping(target = "description")
    @Mapping(target = "status")
    @Mapping(target = "createdAt")
    @Mapping(target = "updatedAt")
    TaskResponse toResponse(Task entity);
}
