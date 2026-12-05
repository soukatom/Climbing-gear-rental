package cz.cvut.fit.soukatom.service.impl;

import cz.cvut.fit.soukatom.dto.UserCreateDto;
import cz.cvut.fit.soukatom.dto.UserDto;
import cz.cvut.fit.soukatom.dto.UserPasswordDto;
import cz.cvut.fit.soukatom.dto.UserUpdateDto;
import cz.cvut.fit.soukatom.dto.mapper.UserMapper;
import cz.cvut.fit.soukatom.entity.Rental;
import cz.cvut.fit.soukatom.entity.User;
import cz.cvut.fit.soukatom.exception.EntityAlreadyExistsException;
import cz.cvut.fit.soukatom.exception.EntityNotFoundException;
import cz.cvut.fit.soukatom.exception.IllegalStateException;
import cz.cvut.fit.soukatom.repository.RentalRepository;
import cz.cvut.fit.soukatom.repository.UserRepository;
import cz.cvut.fit.soukatom.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RentalRepository rentalRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, RentalRepository rentalRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.rentalRepository = rentalRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    private User getEntityById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User " + userId + " not found"));
    }

    @Override
    public UserDto create(UserCreateDto userCreateDto) {
        User user = userMapper.toEntity(userCreateDto);
        if (userRepository.existsByEmail(user.getEmail()))
            throw new EntityAlreadyExistsException("User with " + user.getEmail() + " already exists");
        if (userRepository.existsByPhone(user.getPhone()))
            throw new EntityAlreadyExistsException("User with " + user.getPhone() + " already exists");
        user.setRole(User.UserRole.ROLE_CUSTOMER);
        user.setPassword(passwordEncoder.encode(userCreateDto.getPassword()));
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
            throw new EntityAlreadyExistsException("Email " + newEmail + " already used by another user");
        if (!user.getPhone().equals(newPhone) && userRepository.existsByPhone(newPhone))
            throw new EntityAlreadyExistsException("Phone " + newPhone + " already used by another user");
        userMapper.updateEntity(userUpdateDto, user);
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public void updatePassword(Long userId, UserPasswordDto userPasswordDto) {
        User user = getEntityById(userId);
        user.setPassword(passwordEncoder.encode(userPasswordDto.getPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void delete(Long userId) {
        User user = getEntityById(userId);
        List<Rental> rentals = rentalRepository.findByUser(user);

        boolean hasActiveRental = rentals.stream()
                .anyMatch(r -> r.getReturnDateTime() == null);
        if (hasActiveRental) {
            throw new IllegalStateException("Cannot delete account with active rentals");
        }

        rentalRepository.deleteAll(rentals);
        rentalRepository.flush();
        userRepository.delete(user);
    }
}
