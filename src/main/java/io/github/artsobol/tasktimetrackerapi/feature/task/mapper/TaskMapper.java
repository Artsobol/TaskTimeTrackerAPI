package io.github.artsobol.tasktimetrackerapi.feature.task.mapper;

import io.github.artsobol.tasktimetrackerapi.config.persistance.MapStructConfig;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.response.TaskResponse;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface TaskMapper {

    TaskResponse toResponse(Task entity);
}
