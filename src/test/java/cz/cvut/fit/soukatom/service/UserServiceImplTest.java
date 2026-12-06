package cz.cvut.fit.soukatom.service;

import cz.cvut.fit.soukatom.dto.UserCreateDto;
import cz.cvut.fit.soukatom.dto.UserDto;
import cz.cvut.fit.soukatom.dto.mapper.UserMapper;
import cz.cvut.fit.soukatom.entity.User;
import cz.cvut.fit.soukatom.exception.EntityAlreadyExistsException;
import cz.cvut.fit.soukatom.exception.EntityNotFoundException;
import cz.cvut.fit.soukatom.repository.RentalRepository;
import cz.cvut.fit.soukatom.repository.UserRepository;
import cz.cvut.fit.soukatom.service.impl.UserServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @Mock
    UserRepository userRepository;
    @Mock
    RentalRepository rentalRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @Spy
    UserMapper userMapper = Mappers.getMapper(UserMapper.class);
    @InjectMocks
    UserServiceImpl userService;

    @Test
    @DisplayName("findById: return found user")
    void findByIdReturnUser() {
        User user = new User("Jan", "Novák", LocalDate.now(), "777666555", "novakjan@email.com", passwordEncoder.encode("x"));
        user.setUserId(0L);
        when(userRepository.findById(0L))
                .thenReturn(Optional.of(user));
        UserDto result = userService.findById(0L);
        assertThat(result.getFirstName().equals("Jan")).isTrue();
        assertThat(result.getLastName().equals("Novák")).isTrue();
    }

    @Test
    @DisplayName("findById: user doesnt exist -> EntityNotFound")
    void findByIdThrowsWhenUserDoesntExist() {
        assertThatThrownBy(() -> userService.findById(0L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("" + 0L);
    }

    @Test
    @DisplayName("create: existing user email -> EntityAlreadyExistsException")
    void createThrowsWhenEmailExists() {
        when(userRepository.existsByEmail("novakjan@email.com")).thenReturn(true);
        UserCreateDto newTestUser = new UserCreateDto("Jan", "Novák", LocalDate.now(), "777666555", "novakjan@email.com", passwordEncoder.encode("x"));
        assertThatThrownBy(() -> userService.create(newTestUser))
                .isInstanceOf(EntityAlreadyExistsException.class)
                .hasMessageContaining("novakjan@email.com");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("create: existing user phone -> EntityAlreadyExistsException")
    void createThrowsWhenPhoneExists() {
        when(userRepository.existsByPhone("777666555")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(new UserCreateDto("Jan", "Novák", LocalDate.now(), "777666555", "novakjan@email.com", passwordEncoder.encode("x"))))
                .isInstanceOf(EntityAlreadyExistsException.class)
                .hasMessageContaining("777666555");

        verify(userRepository, never()).save(any());
    }
}
