package cz.cvut.fit.soukatom.repository;

import cz.cvut.fit.soukatom.entity.User;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    TestEntityManager testEntityManager;

    private User persistUser(String email, String phone) {
        User user = new User(
                "Jan",
                "Novák",
                LocalDate.of(1998, 3, 10),
                phone,
                email,
                "encodedPassword"
        );
        user.setRole(User.UserRole.ROLE_CUSTOMER);
        User saved = testEntityManager.persistAndFlush(user);
        testEntityManager.clear();
        return saved;
    }

    @Test
    @DisplayName("findByEmail: existing user -> returns Optional with user")
    void findByEmailReturnsUser() {
        persistUser("jan.novak@example.com", "+420602444555");

        Optional<User> result = userRepository.findByEmail("jan.novak@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getFirstName()).isEqualTo("Jan");
        assertThat(result.get().getPhone()).isEqualTo("+420602444555");
    }

    @Test
    @DisplayName("findByEmail: unknown email -> returns empty Optional")
    void findByEmailReturnsEmptyWhenNotFound() {
        Optional<User> result = userRepository.findByEmail("nikdo@example.com");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("existsByEmail: returns true for existing and false for unknown email")
    void existsByEmailChecksExistence() {
        persistUser("jan.novak@example.com", "+420602444555");

        assertThat(userRepository.existsByEmail("jan.novak@example.com")).isTrue();
        assertThat(userRepository.existsByEmail("jiny@example.com")).isFalse();
    }

    @Test
    @DisplayName("existsByPhone: returns true for existing and false for unknown phone")
    void existsByPhoneChecksExistence() {
        persistUser("jan.novak@example.com", "+420602444555");

        assertThat(userRepository.existsByPhone("+420602444555")).isTrue();
        assertThat(userRepository.existsByPhone("+420999888777")).isFalse();
    }

    @Test
    @DisplayName("save: duplicate email violates unique constraint")
    void duplicateEmailThrowsConstraintViolation() {
        persistUser("jan.novak@example.com", "+420602444555");

        User duplicate = new User(
                "Petr",
                "Dvořák",
                LocalDate.of(1995, 5, 5),
                "+420777111222",
                "jan.novak@example.com",
                "encodedPassword"
        );

        assertThatThrownBy(() -> testEntityManager.persistAndFlush(duplicate))
                .isInstanceOf(ConstraintViolationException.class);
    }
}
