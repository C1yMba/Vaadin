package com.example.application.services;

import com.example.application.data.entity.ProjectEntity;
import com.example.application.data.entity.UserEntity;
import com.example.application.data.repository.ProjectRepository;
import com.example.application.data.repository.UserRepository;
import com.example.application.exceptions.BadRequestException;
import com.example.application.security.AuthenticatedUser;
import jakarta.transaction.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

//    public List<ProjectEntity> fetchProjects(Optional<String> optionalPrefixName) {
//        return optionalPrefixName.map(prefixName ->
//                        projectRepository.streamAllByNameStartsWithIgnoreCase(prefixName))
//                .orElseGet(projectRepository::findAll);
//    }
    @Transactional
    public List<ProjectEntity> fetchProjectsByUser(Optional<String> optionalPrefixName) {
        String userName = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity loggedUser = userRepository.findByUsernameUser(userName);
        return optionalPrefixName.map(prefixName ->
                        projectRepository.streamAllByUserIdAndNameStartsWithIgnoreCase(loggedUser.getId(), prefixName)
                                .collect(Collectors.toList()))
                .orElseGet(() -> projectRepository.findAllByUserId(loggedUser.getId()));
    }

    public ProjectEntity createProject(String name) {
        if (name.trim().isEmpty()) {
            throw new BadRequestException("Name can't be empty");
        }
        if (projectRepository.existsByName(name)) {
            throw new BadRequestException(String.format("Project \"%s\" already exists.", name));
        }
        String userName = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity loggedUser = userRepository.findByUsernameUser(userName);
        return projectRepository.save(
                ProjectEntity.builder()
                        .name(name)
                        .userId(loggedUser.getId())
                        .build()
        );
    }

    public ProjectEntity editProject(ProjectEntity project) {
        if (project.getName().trim().isEmpty()) {
            throw new BadRequestException("Name can't be empty");
        }

        ProjectEntity existingProject = projectRepository.findById(project.getId())
                .orElseThrow(() -> new BadRequestException("Project not found"));

        if (projectRepository.existsByNameAndIdNot(project.getName(), project.getId())) {
            throw new BadRequestException(String.format("Project \"%s\" already exists.", project.getName()));
        }

        existingProject.setName(project.getName());
        existingProject.setUpdatedAt(Instant.now());
        return projectRepository.save(existingProject);
    }

    public void deleteProject(Long projectId) {
        ProjectEntity existingProject = projectRepository.findById(projectId)
                .orElseThrow(() -> new BadRequestException("Project not found"));

        projectRepository.delete(existingProject);
    }
}
