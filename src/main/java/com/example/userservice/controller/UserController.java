package com.example.userservice.controller;

import com.example.userservice.dto.UserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.dto.UserResponseHateoas;
import com.example.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/users")
@Tag(name = "User Controller", description = "API для управления пользователями")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Получить всех пользователей", description = "Возвращает список всех пользователей")
    @ApiResponse(responseCode = "200", description = "Список успешно получен")
    public ResponseEntity<CollectionModel<UserResponseHateoas>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();

        List<UserResponseHateoas> usersWithLinks = users.stream()
                .map(this::toHateoasResponse)
                .collect(Collectors.toList());

        Link createLink = linkTo(methodOn(UserController.class).createUser(null)).withRel("create");
        Link selfLink = linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel();

        CollectionModel<UserResponseHateoas> result = CollectionModel.of(usersWithLinks, selfLink, createLink);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Найти пользователя по ID", description = "Возвращает пользователя по указанному идентификатору")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public ResponseEntity<UserResponseHateoas> getUserById(
            @Parameter(description = "ID пользователя", example = "1")
            @PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        UserResponseHateoas hateoasResponse = toHateoasResponse(user);
        return ResponseEntity.ok(hateoasResponse);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Найти пользователя по Email", description = "Возвращает пользователя по указанному email")
    public ResponseEntity<UserResponseHateoas> getUserByEmail(
            @Parameter(description = "Email пользователя", example = "user@example.com")
            @PathVariable String email) {
        UserResponse user = userService.getUserByEmail(email);
        UserResponseHateoas hateoasResponse = toHateoasResponse(user);
        return ResponseEntity.ok(hateoasResponse);
    }

    @PostMapping
    @Operation(summary = "Создать пользователя", description = "Создаёт нового пользователя и отправляет событие в Kafka")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь создан"),
            @ApiResponse(responseCode = "400", description = "Неверные данные или email уже существует")
    })
    public ResponseEntity<UserResponseHateoas> createUser(
            @Valid @RequestBody UserRequest request) {
        UserResponse user = userService.createUser(request);
        UserResponseHateoas hateoasResponse = toHateoasResponse(user);

        // Не добавляем лишнюю ссылку "all" здесь — она уже есть в toHateoasResponse

        return ResponseEntity.status(HttpStatus.CREATED).body(hateoasResponse);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить пользователя", description = "Обновляет данные существующего пользователя")
    public ResponseEntity<UserResponseHateoas> updateUser(
            @Parameter(description = "ID пользователя", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request) {
        UserResponse user = userService.updateUser(id, request);
        UserResponseHateoas hateoasResponse = toHateoasResponse(user);
        return ResponseEntity.ok(hateoasResponse);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя", description = "Удаляет пользователя и отправляет событие в Kafka")
    @ApiResponse(responseCode = "204", description = "Пользователь удалён")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID пользователя", example = "1")
            @PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // Вспомогательный метод для добавления HATEOAS ссылок
    private UserResponseHateoas toHateoasResponse(UserResponse user) {
        UserResponseHateoas hateoasResponse = new UserResponseHateoas(user);

        // Ссылка на самого себя
        hateoasResponse.add(linkTo(methodOn(UserController.class).getUserById(user.getId())).withSelfRel());

        // Ссылка на всех пользователей (только один раз!)
        hateoasResponse.add(linkTo(methodOn(UserController.class).getAllUsers()).withRel("all"));

        // Ссылка на обновление
        hateoasResponse.add(linkTo(methodOn(UserController.class).updateUser(user.getId(), null)).withRel("update"));

        // Ссылка на удаление
        hateoasResponse.add(linkTo(methodOn(UserController.class).deleteUser(user.getId())).withRel("delete"));

        return hateoasResponse;
    }
}