package cz.cvut.fit.soukatom.controller;

import cz.cvut.fit.soukatom.config.MyUserDetails;
import cz.cvut.fit.soukatom.dto.UserCreateDto;
import cz.cvut.fit.soukatom.dto.UserDto;
import cz.cvut.fit.soukatom.dto.UserPasswordDto;
import cz.cvut.fit.soukatom.dto.UserUpdateDto;
import cz.cvut.fit.soukatom.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    @Operation(summary = "Get all users")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping
    public ResponseEntity<List<UserDto>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    @Operation(summary = "Get current authenticated user")
    @ApiResponse(responseCode = "200", description = "Current user found")
    @GetMapping("/me")
    public ResponseEntity<UserDto> getMe(@AuthenticationPrincipal MyUserDetails principal) {
        return ResponseEntity.ok(userService.findById(principal.getId()));
    }

    @Operation(summary = "Get user by ID")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE') or #userId == principal.id")
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(@PathVariable(value = "id") Long userId) {
        return ResponseEntity.ok(userService.findById(userId));
    }

    @Operation(summary = "Create new user")
    @ApiResponse(responseCode = "201", description = "User created")
    @ApiResponse(responseCode = "400", description = "Invalid data", content = @Content)
    @ApiResponse(responseCode = "409", description = "User already exists", content = @Content)
    @PostMapping
    public ResponseEntity<UserDto> create(@RequestBody UserCreateDto userCreateDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(userCreateDto));
    }

    @Operation(summary = "Update user")
    @ApiResponse(responseCode = "200", description = "User updated")
    @ApiResponse(responseCode = "400", description = "Invalid data", content = @Content)
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "Email or phone already in use", content = @Content)
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable(value = "id") Long userId, @RequestBody UserUpdateDto userUpdateDto) {
        return ResponseEntity.ok(userService.update(userId, userUpdateDto));
    }

    @Operation(summary = "Update user password")
    @ApiResponse(responseCode = "204", description = "Password updated")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> updatePassword(@PathVariable(value = "id") Long userId, @RequestBody UserPasswordDto userPasswordDto) {
        userService.updatePassword(userId, userPasswordDto);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete user")
    @ApiResponse(responseCode = "204", description = "User deleted")
    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    @ApiResponse(responseCode = "409", description = "User has active rentals", content = @Content)
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long userId) {
        userService.delete(userId);
        return ResponseEntity.noContent().build();
    }

}
