package cz.cvut.fit.soukatom.service.impl;

import cz.cvut.fit.soukatom.dto.UserCreateDto;
import cz.cvut.fit.soukatom.dto.UserDto;
import cz.cvut.fit.soukatom.dto.UserPasswordDto;
import cz.cvut.fit.soukatom.dto.UserUpdateDto;
import cz.cvut.fit.soukatom.dto.mapper.UserMapper;
import cz.cvut.fit.soukatom.entity.User;
import cz.cvut.fit.soukatom.exception.EntityAlreadyExistsException;
import cz.cvut.fit.soukatom.exception.EntityNotFoundException;
import cz.cvut.fit.soukatom.repository.UserRepository;
import cz.cvut.fit.soukatom.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    private User getEntityById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User " + userId + " not found"));
    }

    @Override
    public UserDto create(UserCreateDto userCreateDto) {
        User user = userMapper.toEntity(userCreateDto);
        if (userRepository.existsByEmail(user.getEmail()) || userRepository.existsByPhone(user.getPhone()))
            throw new EntityAlreadyExistsException("User already exists");
        user.setRole(User.UserRole.ROLE_CUSTOMER);
        userRepository.save(user);
        return userMapper.toDto(user);
    }

    @Override
    public UserDto findById(Long userId) {
        return userMapper.toDto(getEntityById(userId));
    }

    @Override
    public List<UserDto> getAll() {
        List<User> users = userRepository.findAll();
        return users.stream().map(userMapper::toDto).toList();
    }

    @Override
    public UserDto update(Long userId, UserUpdateDto userUpdateDto) {
        User user = getEntityById(userId);
        String newEmail = userUpdateDto.getEmail();
        String newPhone = userUpdateDto.getPhone();
        if (!user.getEmail().equals(newEmail) && userRepository.existsByEmail(newEmail))
            throw new EntityAlreadyExistsException("Email already used by another user");
        if (!user.getPhone().equals(newPhone) && userRepository.existsByPhone(newPhone))
            throw new EntityAlreadyExistsException("Phone already used by another user");
        userMapper.updateEntity(userUpdateDto, user);
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public void updatePassword(Long userId, UserPasswordDto userPasswordDto) {
        User user = getEntityById(userId);
        user.setPassword(userPasswordDto.getPassword());
        userRepository.save(user);
    }

    @Override
    public void delete(Long userId) {
        userRepository.delete(getEntityById(userId));
    }
}
