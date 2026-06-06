package com.example.userservice.service;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.entity.User;
import com.example.userservice.exception.UserNotFoundException;
import com.example.userservice.mapper.UserMapper;
import com.example.userservice.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EventPublisherService eventPublisher;

    // Убрали userMapper из конструктора, потому что у него статические методы
    public UserServiceImpl(UserRepository userRepository, EventPublisherService eventPublisher) {
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public UserResponse createUser(UserRequest request) {
        log.info("Creating user with email: {}", request.getEmail());

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("User with email " + request.getEmail() + " already exists");
        }

        if (request.getAge() != null && request.getAge() < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }

        User user = UserMapper.toEntity(request);
        User savedUser = userRepository.save(user);
        log.info("User created with id: {}", savedUser.getId());

        eventPublisher.sendUserEvent("CREATE", savedUser.getEmail());

        return UserMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse getUserById(Long id) {
        log.info("Fetching user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        return UserMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse getUserByEmail(String email) {
        log.info("Fetching user with email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User with email " + email + " not found"));

        return UserMapper.toResponse(user);
    }

    @Override
    @Transactional
    public List<UserResponse> getAllUsers() {
        log.info("Fetching all users");

        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)  // ← через КЛАСС
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        log.info("Updating user with id: {}", id);

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        if (!existingUser.getEmail().equals(request.getEmail())) {
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new RuntimeException("Email " + request.getEmail() + " already used by another user");
            }
        }

        UserMapper.updateEntity(existingUser, request);
        User updatedUser = userRepository.save(existingUser);

        return UserMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        log.info("Deleting user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        String email = user.getEmail();
        userRepository.deleteById(id);
        log.info("User deleted with id: {}", id);

        eventPublisher.sendUserEvent("DELETE", email);
    }
}