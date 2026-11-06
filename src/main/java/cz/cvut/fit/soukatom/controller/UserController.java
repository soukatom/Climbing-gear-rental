package cz.cvut.fit.soukatom.controller;

import cz.cvut.fit.soukatom.dto.UserCreateDto;
import cz.cvut.fit.soukatom.dto.UserDto;
import cz.cvut.fit.soukatom.dto.UserPasswordDto;
import cz.cvut.fit.soukatom.dto.UserUpdateDto;
import cz.cvut.fit.soukatom.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/users")
@Tag(name = "Users", description = "Endpoints for managing users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Get all users",
            description = "Return a list of all users in userDto format",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of users retrieved successfully",
                        content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class)))
            }
    )
    @GetMapping
    public ResponseEntity<List<UserDto>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    @Operation(
            summary = "Get user by id",
            description = "Return user found by an id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User retrieved successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = UserDto.class))),
                    @ApiResponse(responseCode = "404", description = "User not found",
                            content = @Content)
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(@PathVariable(value = "id") Long userId) {
        return ResponseEntity.ok(userService.findById(userId));
    }

    @Operation(
            summary = "Create new user",
            description = "Create user based on entered data",
            responses = {
                    @ApiResponse(responseCode = "201", description = "User created successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = UserDto.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid data or user already exists",
                            content = @Content)
            }
    )
    @PostMapping
    public ResponseEntity<UserDto> create(@RequestBody UserCreateDto userCreateDto) {
        return ResponseEntity.ok(userService.create(userCreateDto));
    }

    @Operation(
            summary = "Update user",
            description = "Update an existing user",
            responses = {
                    @ApiResponse(responseCode = "201", description = "User updated successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = UserDto.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid data",
                            content = @Content),
                    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable(value = "id") Long userId, @RequestBody UserUpdateDto userUpdateDto) {
        return ResponseEntity.ok(userService.update(userId, userUpdateDto));
    }

    @Operation(
            description = "Update password",
            summary = "Updates the password for a specific user",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Password updated successfully"),
                    @ApiResponse(responseCode = "404", description = "User Not Found", content = @Content)
            }
    )
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> updatePassword(@PathVariable(value = "id") Long userId, @RequestBody UserPasswordDto userPasswordDto) {
        userService.updatePassword(userId, userPasswordDto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            description = "Delete user",
            summary = "Delete a specific user",
            responses = {
                    @ApiResponse(responseCode = "204", description = "User deleted successfully"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long userId) {
        userService.delete(userId);
        return ResponseEntity.ok().build();
    }

}
