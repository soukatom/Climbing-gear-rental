package cz.cvut.fit.soukatom.controller;

import cz.cvut.fit.soukatom.dto.UserCreateDto;
import cz.cvut.fit.soukatom.dto.UserDto;
import cz.cvut.fit.soukatom.dto.UserPasswordDto;
import cz.cvut.fit.soukatom.dto.UserUpdateDto;
import cz.cvut.fit.soukatom.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(@PathVariable(value = "id") Long userId) {
        return ResponseEntity.ok(userService.findById(userId));
    }

    @PostMapping
    public ResponseEntity<UserDto> create(@RequestBody UserCreateDto userCreateDto) {
        return ResponseEntity.ok(userService.create(userCreateDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable(value = "id") Long userId, @RequestBody UserUpdateDto userUpdateDto) {
        return ResponseEntity.ok(userService.update(userId, userUpdateDto));
    }

    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> updatePassword(@PathVariable(value = "id") Long userId, @RequestBody UserPasswordDto userPasswordDto) {
        userService.updatePassword(userId, userPasswordDto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(value = "id") Long userId) {
        userService.delete(userId);
        return ResponseEntity.ok().build();
    }

}
