package com.example.application.data.repository;

import com.example.application.data.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    List<UserEntity> streamAllByUsernameStartsWith(String name);
    @Query("SELECT u FROM UserEntity u WHERE u.username = :username")
    UserEntity findByUsernameUser(String username);
}
