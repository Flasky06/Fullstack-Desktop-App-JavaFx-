package com.bony.TodoApplication.service;

import com.bony.TodoApplication.domain.dto.TaskDto;
import com.bony.TodoApplication.domain.entity.Task;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface TaskService {
    TaskDto createTask(TaskDto taskDto);

    List<TaskDto> listTasks();

    TaskDto getTaskById(UUID taskId);

    TaskDto updateTask(TaskDto taskDto, UUID taskId);

    TaskDto updateTaskFields(UUID taskId, Map<String, Object> updates);

    void deleteTask(UUID taskId);
}
