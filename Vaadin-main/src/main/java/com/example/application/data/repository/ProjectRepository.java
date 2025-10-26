package com.example.application.data.repository;

import com.example.application.data.entity.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public interface ProjectRepository extends JpaRepository<ProjectEntity,Long> {

    List<ProjectEntity> findAllByUserId(Long userId);
    Stream<ProjectEntity> streamAllByUserIdAndNameStartsWithIgnoreCase(Long Id, String name);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long projectId);
}
