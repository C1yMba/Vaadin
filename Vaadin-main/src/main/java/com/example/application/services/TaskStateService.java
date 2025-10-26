package com.example.application.services;

import com.example.application.data.entity.ProjectEntity;
import com.example.application.data.entity.TaskStateEntity;
import com.example.application.data.repository.TaskStateRepository;
import com.example.application.exceptions.BadRequestException;
import com.example.application.services.helpers.ServiceHelper;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class TaskStateService {
    TaskStateRepository taskStateRepository;

    ServiceHelper serviceHelper;

    @Transactional
    public List<TaskStateEntity> getTaskStates(Long projectId) {
        ProjectEntity project = serviceHelper.getProjectOrThrowException(projectId);
        return project.getTaskStates();
    }

    public TaskStateEntity createTaskState(Long projectId, String taskStateName) {
        if (taskStateName.trim().isEmpty()) {
            throw new BadRequestException("Task state name can't be empty!");
        }
        ProjectEntity project = serviceHelper.getProjectOrThrowException(projectId);
        Optional<TaskStateEntity> optionalAnotherTaskState = Optional.empty();
        for (TaskStateEntity taskState : project.getTaskStates()) {
            if (taskState.getName().equalsIgnoreCase(taskStateName)) {
                throw new BadRequestException(String.format("Task state \"%s \"already exists", taskStateName));
            }
            if (!taskState.getRightTaskState().isPresent()) {
                optionalAnotherTaskState = Optional.of(taskState);
                break;
            }
        }

        TaskStateEntity taskState = taskStateRepository.saveAndFlush(
                TaskStateEntity.builder()
                        .name(taskStateName)
                        .project(project)
                        .build()
        );

        optionalAnotherTaskState
                .ifPresent(anotherTaskState -> {
                    taskState.setLeftTaskState(anotherTaskState);
                    anotherTaskState.setRightTaskState(taskState);

                    taskStateRepository.saveAndFlush(anotherTaskState);
                });

        return taskStateRepository.saveAndFlush(taskState);
    }

    public TaskStateEntity updateTaskState(Long taskStateId, String taskStateName) {
        if (taskStateName.trim().isEmpty()) {
            throw new BadRequestException("Task state name can't be empty!");
        }

        TaskStateEntity taskState = serviceHelper.getTaskStateOrThrowException(taskStateId);

        taskStateRepository
                .findTaskStateEntityByProjectIdAndNameContainsIgnoreCase(
                        taskState.getProject().getId(),
                        taskStateName)
                .filter(anotherTaskState -> !anotherTaskState.getId().equals(taskStateId))
                .ifPresent(anotherTaskState -> {
                    throw new BadRequestException(String.format("Task State \"%s\" already exists.", taskStateName));
                });
        taskState.setName(taskStateName);
        return taskStateRepository.saveAndFlush(taskState);
    }

//    public void changeTaskStatePosition(Long taskStateId, Optional<Long> optionalLeftTaskStateId) {
//        TaskStateEntity changeTaskState = serviceHelper.getTaskStateOrThrowException(taskStateId);
//        ProjectEntity project = changeTaskState.getProject();
//
//        Optional<TaskStateEntity> optionalNewLeftTaskState = optionalLeftTaskStateId
//                .map(leftTaskStateId -> {
//
//                    if (taskStateId.equals(leftTaskStateId)) {
//                        throw new BadRequestException("Left task state id equals changed task state.");
//                    }
//
//                    TaskStateEntity leftTaskStateEntity = serviceHelper.getTaskStateOrThrowException(leftTaskStateId);
//
//                    if (!project.getId().equals(leftTaskStateEntity.getProject().getId())) {
//                        throw new BadRequestException("Task state position can be changed within the same project.");
//                    }
//
//                    return leftTaskStateEntity;
//                });
//
//        Optional<TaskStateEntity> optionalNewRightTaskState;
//        if (!optionalNewLeftTaskState.isPresent()) {
//
//            optionalNewRightTaskState = project
//                    .getTaskStates()
//                    .stream()
//                    .filter(anotherTaskState -> !anotherTaskState.getLeftTaskState().isPresent())
//                    .findAny();
//        } else {
//
//            optionalNewRightTaskState = optionalNewLeftTaskState
//                    .get()
//                    .getRightTaskState();
//        }
//
//        replaceOldTaskStatePosition(changeTaskState);
//
//        if (optionalNewLeftTaskState.isPresent()) {
//
//            TaskStateEntity newLeftTaskState = optionalNewLeftTaskState.get();
//
//            newLeftTaskState.setRightTaskState(changeTaskState);
//
//            changeTaskState.setLeftTaskState(newLeftTaskState);
//        } else {
//            changeTaskState.setLeftTaskState(null);
//        }
//
//        if (optionalNewRightTaskState.isPresent()) {
//
//            TaskStateEntity newRightTaskState = optionalNewRightTaskState.get();
//
//            newRightTaskState.setLeftTaskState(changeTaskState);
//
//            changeTaskState.setRightTaskState(newRightTaskState);
//        } else {
//            changeTaskState.setRightTaskState(null);
//        }
//
//        taskStateRepository.saveAndFlush(changeTaskState);
//
//        optionalNewLeftTaskState
//                .ifPresent(taskStateRepository::saveAndFlush);
//
//        optionalNewRightTaskState
//                .ifPresent(taskStateRepository::saveAndFlush);
//    }

    public void deleteTaskState(Long taskStateId) {
        TaskStateEntity changeTaskState = serviceHelper.getTaskStateOrThrowException(taskStateId);
        replaceOldTaskStatePosition(changeTaskState);
        taskStateRepository.delete(changeTaskState);
    }

    private void replaceOldTaskStatePosition(TaskStateEntity changeTaskState) {
        Optional<TaskStateEntity> optionalOldLeftTaskState = changeTaskState.getLeftTaskState();
        Optional<TaskStateEntity> optionalOldRightTaskState = changeTaskState.getRightTaskState();

        optionalOldLeftTaskState
                .ifPresent(it -> {
                    it.setRightTaskState(optionalOldRightTaskState.orElse(null));
                    taskStateRepository.saveAndFlush(it);
                });
        optionalOldRightTaskState
                .ifPresent(it -> {
                    it.setLeftTaskState(optionalOldLeftTaskState.orElse(null));
                    taskStateRepository.saveAndFlush(it);
                });
    }
}


