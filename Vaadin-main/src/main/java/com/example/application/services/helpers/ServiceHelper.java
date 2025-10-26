package com.example.application.services.helpers;

import com.example.application.data.entity.ProjectEntity;
import com.example.application.data.entity.TaskEntity;
import com.example.application.data.entity.TaskStateEntity;
import com.example.application.data.entity.UserEntity;
import com.example.application.data.repository.ProjectRepository;
import com.example.application.data.repository.TaskRepository;
import com.example.application.data.repository.TaskStateRepository;
import com.example.application.data.repository.UserRepository;
import com.example.application.exceptions.NotFoundException;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Component
@Transactional
public class ServiceHelper {
    ProjectRepository projectRepository;
    TaskStateRepository taskStateRepository;
    TaskRepository taskRepository;
    UserRepository userRepository;
    public ProjectEntity getProjectOrThrowException(Long projectId) {
        return projectRepository
                .findById(projectId)
                .orElseThrow(() -> new NotFoundException(String.format("Project with \"%s\" doesn't exists.",
                        projectId))
                );
    }
    public TaskStateEntity getTaskStateOrThrowException(Long taskStateId) {
        return taskStateRepository
                .findById(taskStateId)
                .orElseThrow(() -> new NotFoundException(String.format("Task State with \"%s\" doesn't exists.",
                        taskStateId))
                );
    }

    public TaskEntity getTaskOrThrowException(Long taskId) {
        return taskRepository
                .findById(taskId)
                .orElseThrow(() -> new NotFoundException(String.format("Task with \"%s\" doesn't exists.",
                        taskId))
                );
    }

    public UserEntity getUserOrThrowException(Long userId) {
        return userRepository
                .findById(userId)
                .orElseThrow(() -> new NotFoundException(String.format("User with \"%s\" doesn't exists.",
                        userId))
                );
    }

}
