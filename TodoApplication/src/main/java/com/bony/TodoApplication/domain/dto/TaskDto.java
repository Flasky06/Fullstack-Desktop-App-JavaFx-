package com.bony.TodoApplication.domain.dto;

import com.bony.TodoApplication.domain.model.Status;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskDto {
    private UUID id;
    private String title;
    private String description;
    private Status status;
    private LocalDateTime dueDate;
}
