package com.example.userservice.controller;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.dto.UserResponseHateoas;
import com.example.userservice.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerHateoasTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private UserResponse testUserResponse;
    private UserRequest testUserRequest;

    @BeforeEach
    void setUp() {
        testUserResponse = new UserResponse(
                1L,
                "Test User",
                "test@example.com",
                25,
                LocalDateTime.now()
        );

        testUserRequest = new UserRequest("Test User", "test@example.com", 25);
    }

    @Test
    void getAllUsers_ShouldReturnCollectionModelWithLinks() {
        List<UserResponse> users = Arrays.asList(testUserResponse);
        when(userService.getAllUsers()).thenReturn(users);

        ResponseEntity<CollectionModel<UserResponseHateoas>> response = userController.getAllUsers();

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        CollectionModel<UserResponseHateoas> collectionModel = response.getBody();
        assertNotNull(collectionModel);

        assertTrue(collectionModel.getLinks().stream()
                .anyMatch(link -> link.getRel().value().equals("self")));
        assertTrue(collectionModel.getLinks().stream()
                .anyMatch(link -> link.getRel().value().equals("create")));
    }

    @Test
    void getAllUsers_WhenNoUsers_ShouldReturnEmptyCollectionWithLinks() {
        when(userService.getAllUsers()).thenReturn(Arrays.asList());

        ResponseEntity<CollectionModel<UserResponseHateoas>> response = userController.getAllUsers();

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        CollectionModel<UserResponseHateoas> collectionModel = response.getBody();
        assertNotNull(collectionModel);
        assertTrue(collectionModel.getContent().isEmpty());
        assertFalse(collectionModel.getLinks().isEmpty());
    }

    @Test
    void getUserById_ShouldReturnUserWithSelfLink() {
        when(userService.getUserById(1L)).thenReturn(testUserResponse);

        ResponseEntity<UserResponseHateoas> response = userController.getUserById(1L);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        UserResponseHateoas hateoasUser = response.getBody();
        assertNotNull(hateoasUser);
        assertEquals(testUserResponse.getId(), hateoasUser.getId());

        assertTrue(hateoasUser.getLinks().stream()
                .anyMatch(link -> link.getRel().value().equals("self") &&
                        link.getHref().contains("/users/1")));
    }

    @Test
    void createUser_ShouldReturnUserWithLinks() {
        when(userService.createUser(any(UserRequest.class))).thenReturn(testUserResponse);

        ResponseEntity<UserResponseHateoas> response = userController.createUser(testUserRequest);

        assertNotNull(response);
        assertEquals(201, response.getStatusCodeValue());

        UserResponseHateoas hateoasUser = response.getBody();
        assertNotNull(hateoasUser);

        assertTrue(hateoasUser.getLinks().stream()
                .anyMatch(link -> link.getRel().value().equals("all")));
    }

    @Test
    void updateUser_ShouldReturnUpdatedUserWithLinks() {
        UserResponse updatedUser = new UserResponse(
                1L,
                "Updated Name",
                "updated@example.com",
                30,
                LocalDateTime.now()
        );
        when(userService.updateUser(eq(1L), any(UserRequest.class))).thenReturn(updatedUser);

        ResponseEntity<UserResponseHateoas> response = userController.updateUser(1L, testUserRequest);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        UserResponseHateoas hateoasUser = response.getBody();
        assertNotNull(hateoasUser);
        assertEquals("Updated Name", hateoasUser.getName());

        assertTrue(hateoasUser.getLinks().stream()
                .anyMatch(link -> link.getRel().value().equals("self")));
        assertTrue(hateoasUser.getLinks().stream()
                .anyMatch(link -> link.getRel().value().equals("all")));
    }

    @Test
    void deleteUser_ShouldReturnNoContent() {
        doNothing().when(userService).deleteUser(1L);

        ResponseEntity<Void> response = userController.deleteUser(1L);

        assertNotNull(response);
        assertEquals(204, response.getStatusCodeValue());
        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    void hateoasLinks_ShouldBeCorrectlyFormed() {
        when(userService.getUserById(1L)).thenReturn(testUserResponse);

        ResponseEntity<UserResponseHateoas> response = userController.getUserById(1L);
        UserResponseHateoas hateoasUser = response.getBody();

        assertNotNull(hateoasUser);

        // Проверяем наличие всех ссылок
        assertTrue(hateoasUser.hasLink("self"), "Should have 'self' link");
        assertTrue(hateoasUser.hasLink("all"), "Should have 'all' link");
        assertTrue(hateoasUser.hasLink("update"), "Should have 'update' link");
        assertTrue(hateoasUser.hasLink("delete"), "Should have 'delete' link");

        // Проверяем, что ссылки не пустые
        assertNotNull(hateoasUser.getLink("self").get().getHref());
        assertNotNull(hateoasUser.getLink("all").get().getHref());

        // Проверяем правильность URL
        String allLinkHref = hateoasUser.getLink("all").get().getHref();
        assertTrue(allLinkHref.contains("/users"), "All link should point to /users");

        String selfLinkHref = hateoasUser.getLink("self").get().getHref();
        assertTrue(selfLinkHref.contains("/users/1"), "Self link should point to /users/1");
    }
}