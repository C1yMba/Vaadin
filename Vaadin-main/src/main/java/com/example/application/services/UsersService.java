package com.example.application.services;

import com.example.application.data.entity.UserEntity;
import com.example.application.data.repository.UserRepository;
import com.example.application.exceptions.BadRequestException;
import com.example.application.security.SecurityConfig;
import com.example.application.services.helpers.ServiceHelper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class UsersService {

    public static final String USER_ROLE = "USER";

    UserRepository userRepository;
    ServiceHelper serviceHelper;
    SecurityConfig securityConfig;

    public List<UserEntity> fetchUsers(Optional<String> optionalPrefixName) {
        return optionalPrefixName.map(userRepository::streamAllByUsernameStartsWith)
                .orElseGet(userRepository::findAll);
    }

    public UserEntity createUser(String userName, String password) {
        if (userName.trim().isEmpty()) {
            throw new BadRequestException("UserName can't be empty");
        }
        if (password.trim().isEmpty()) {
            throw new BadRequestException("Password can't be empty");
        }
        userRepository.findByUsername(userName)
                .ifPresent(user -> {
                    throw new BadRequestException(String.format("User \"%s\" already exists.", userName));
                });
        UserEntity user = userRepository.save(
                UserEntity.builder()
                        .username(userName)
                        .password(securityConfig.passwordEncoder().encode(password))
                        .role(USER_ROLE)
                        .build()
        );
        return user;
    }

    public UserEntity editUser(Long userId, Optional<String> userName, Optional<String> password) {
        UserEntity user = serviceHelper.getUserOrThrowException(userId);

        if (userName.isPresent() && !userName.get().trim().isEmpty()) {
            String newUserName = userName.get();
            if (!newUserName.equals(user.getUsername())) {
                userRepository.findByUsername(newUserName)
                        .ifPresent(anotherUser -> {
                            throw new BadRequestException(String.format("User \"%s\" already exists.", newUserName));
                        });

                user.setUsername(newUserName);
            }
        }
        if (password.isPresent() && !password.get().trim().isEmpty()) {
            String newUserPassword = password.get();
            user.setPassword(securityConfig.passwordEncoder().encode(newUserPassword));
        }
        user = userRepository.saveAndFlush(user);
        return user;
    }


    public boolean deleteUser(Long userId) {
        UserEntity user = serviceHelper.getUserOrThrowException(userId);
        try {
            userRepository.deleteById(userId);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete user with ID: " + userId, e);
        }
    }
    public void createDefaultAdmin() {
        if (!userRepository.findByUsername("admin").isPresent()) {
            UserEntity admin = UserEntity.builder()
                    .username("admin")
                    .password(securityConfig.passwordEncoder().encode("123456"))
//                    .password("123456")
                    .role("ADMIN")
                    .build();
            userRepository.save(admin);
        }
    }
}




