package com.bony.TodoApplication.mapper;

import com.bony.TodoApplication.domain.dto.TaskDto;
import com.bony.TodoApplication.domain.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TaskMapper {

    TaskDto toDto(Task task);

    Task toEntity(TaskDto taskDto);
}
