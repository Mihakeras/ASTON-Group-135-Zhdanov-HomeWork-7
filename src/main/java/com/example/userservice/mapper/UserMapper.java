package com.example.userservice.mapper;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.entity.User;

public class UserMapper {

    public static User toEntity(UserRequest request) {
        if (request == null) return null;
        return new User(request.getName(), request.getEmail(), request.getAge());
    }

    public static UserResponse toResponse(User user) {
        if (user == null) return null;
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getAge(), user.getCreatedAt());
    }

    public static void updateEntity(User user, UserRequest request) {
        if (user != null && request != null) {
            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setAge(request.getAge());
        }
    }
}