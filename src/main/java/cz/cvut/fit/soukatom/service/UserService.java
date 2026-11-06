package cz.cvut.fit.soukatom.service;

import cz.cvut.fit.soukatom.dto.UserCreateDto;
import cz.cvut.fit.soukatom.dto.UserDto;
import cz.cvut.fit.soukatom.dto.UserPasswordDto;
import cz.cvut.fit.soukatom.dto.UserUpdateDto;
import cz.cvut.fit.soukatom.entity.User;

import java.time.LocalDate;
import java.util.List;

public interface UserService {
    UserDto create(UserCreateDto user);
    UserDto findById(Long userId);
    List<UserDto> getAll();
    UserDto update(Long userId, UserUpdateDto user);
    void updatePassword(Long userId, UserPasswordDto user);
    void delete(Long userId);
}
