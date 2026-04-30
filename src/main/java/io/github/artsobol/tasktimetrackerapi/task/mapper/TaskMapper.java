package io.github.artsobol.tasktimetrackerapi.task.mapper;

import io.github.artsobol.tasktimetrackerapi.config.persistance.MapStructConfig;
import io.github.artsobol.tasktimetrackerapi.task.dto.response.TaskResponse;
import io.github.artsobol.tasktimetrackerapi.task.entity.Task;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface TaskMapper {

    TaskResponse toResponse(Task entity);
}
