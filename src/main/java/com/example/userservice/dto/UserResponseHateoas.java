package com.example.userservice.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Relation(collectionRelation = "users", itemRelation = "user")
public class UserResponseHateoas extends RepresentationModel<UserResponseHateoas> {

    @JsonUnwrapped
    private UserResponse userResponse;

    public UserResponseHateoas() {}

    public UserResponseHateoas(UserResponse userResponse) {
        this.userResponse = userResponse;
    }

    public UserResponse getUserResponse() {
        return userResponse;
    }

    public void setUserResponse(UserResponse userResponse) {
        this.userResponse = userResponse;
    }

    public Long getId() {
        return userResponse != null ? userResponse.getId() : null;
    }

    public String getName() {
        return userResponse != null ? userResponse.getName() : null;
    }

    public String getEmail() {
        return userResponse != null ? userResponse.getEmail() : null;
    }

    public Integer getAge() {
        return userResponse != null ? userResponse.getAge() : null;
    }

    public LocalDateTime getCreatedAt() {
        return userResponse != null ? userResponse.getCreatedAt() : null;
    }
}