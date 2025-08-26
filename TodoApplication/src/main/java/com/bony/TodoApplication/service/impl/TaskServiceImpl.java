package com.bony.TodoApplication.service.impl;

import com.bony.TodoApplication.domain.dto.TaskDto;
import com.bony.TodoApplication.domain.entity.Task;
import com.bony.TodoApplication.domain.model.Status;
import com.bony.TodoApplication.mapper.TaskMapper;
import com.bony.TodoApplication.repository.TaskRepository;
import com.bony.TodoApplication.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Override
    public TaskDto createTask(TaskDto taskDto) {
        Task task = taskMapper.toEntity(taskDto);
        Task savedTask  = taskRepository.save(task);
        return taskMapper.toDto(savedTask);
    }

    @Override
    public List<TaskDto> listTasks() {
        return taskRepository.findAll()
                .stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());

    }

    @Override
    public TaskDto getTaskById(UUID taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        return taskMapper.toDto(task);
    }

    @Override
    public TaskDto updateTask(TaskDto taskDto, UUID taskId) {
        Task existing = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        existing.setTitle(taskDto.getTitle());
        existing.setDescription(taskDto.getDescription());
        existing.setStatus(taskDto.getStatus());
        existing.setDueDate(taskDto.getDueDate());
        return taskMapper.toDto(taskRepository.save(existing));
    }

    @Override
    public TaskDto updateTaskFields(UUID taskId, Map<String, Object> updates) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        updates.forEach((key, value) -> {
            switch (key) {
                case "title" -> task.setTitle((String) value);
                case "description" -> task.setDescription((String) value);
                case "status" -> task.setStatus(Status.valueOf((String) value));
                case "dueDate" -> task.setDueDate(LocalDateTime.parse((String) value));
                default -> throw new RuntimeException("Unknown field: " + key);
            }
        });

        Task savedTask = taskRepository.save(task);
        return taskMapper.toDto(savedTask);
    }

    @Override
    public void deleteTask(UUID taskId) {
        taskRepository.deleteById(taskId);
    }
}
