package com.example.application.services;

import com.example.application.data.entity.ProjectEntity;
import com.example.application.data.entity.TaskEntity;
import com.example.application.data.entity.TaskStateEntity;
import com.example.application.data.entity.UserEntity;
import com.example.application.data.repository.TaskRepository;
import com.example.application.data.repository.UserRepository;
import com.example.application.exceptions.BadRequestException;
import com.example.application.services.helpers.ServiceHelper;
import jakarta.persistence.EntityNotFoundException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class TaskService {
    TaskRepository taskRepository;
    UserRepository userRepository;
    ServiceHelper serviceHelper;

    public List<TaskEntity> getUserTasks(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        return user.getTasks();
    }

    public List<TaskEntity> getTasksByProject(Long projectId) {
        ProjectEntity project = serviceHelper.getProjectOrThrowException(projectId);
        return project.getTaskStates()
                .stream()
                .flatMap(taskState -> taskState.getTasks().stream())
                .collect(Collectors.toList());
    }

    public List<TaskEntity> getTasks(Long taskStateId){
        TaskStateEntity taskState = serviceHelper.getTaskStateOrThrowException(taskStateId);
        return taskState.getTasks();
    }

    public TaskEntity createTask(Long taskStateId, String taskName, String taskDescription, Long userId){
        if (taskName.trim().isEmpty()){
            throw new BadRequestException("Task name can't be empty!");
        }
        TaskStateEntity taskState = serviceHelper.getTaskStateOrThrowException(taskStateId);

        if (taskState.getTasks().stream().anyMatch(task -> task.getName().equalsIgnoreCase(taskName))) {
            throw new BadRequestException(String.format("Task \"%s\" already exists", taskName));
        }
        TaskEntity task = TaskEntity.builder()
                .name(taskName)
                .description(taskDescription)
                .taskState(taskState)
                .user(serviceHelper.getUserOrThrowException(userId))
                .build();

        return taskRepository.saveAndFlush(task);
    }

    public TaskEntity updateTask(Long taskId,
                                 Optional<String> taskName,
                                 Optional<String> taskDescription) {
        TaskEntity task = serviceHelper.getTaskOrThrowException(taskId);

        if (taskName.isPresent() && !taskName.get().trim().isEmpty()) {
            String newTaskName = taskName.get();
            taskRepository.findTaskEntityByTaskStateIdAndNameContainsIgnoreCase(
                            task.getTaskState().getId(),
                            newTaskName)
                    .filter(anotherTaskState -> !anotherTaskState.getId().equals(taskId))
                    .ifPresent(anotherTaskState -> {
                        throw new BadRequestException(String.format("Task \"%s\" already exists.", newTaskName));
                    });

            task.setName(newTaskName);
        }
        if (taskDescription.isPresent() && !taskDescription.get().trim().isEmpty()) {
            String newTaskDescription = taskDescription.get();
            task.setDescription(newTaskDescription);
        }
        return taskRepository.saveAndFlush(task);
    }

    public TaskEntity changeTaskPosition(Long taskId, Long taskStateId) {
        TaskEntity task = serviceHelper.getTaskOrThrowException(taskId);
        TaskStateEntity newTaskState = serviceHelper.getTaskStateOrThrowException(taskStateId);
        if (task.getTaskState().equals(newTaskState)) {
            throw new BadRequestException("This task already belongs to the specified task state.");
        }
        task.setTaskState(newTaskState);
        return taskRepository.saveAndFlush(task);
    }

    public boolean deleteTask(Long taskId){
        TaskEntity task = serviceHelper.getTaskOrThrowException(taskId);
        try {
            taskRepository.delete(task);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete task with ID: " + taskId, e);
        }
    }

}

