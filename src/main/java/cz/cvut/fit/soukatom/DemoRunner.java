package cz.cvut.fit.soukatom;

import cz.cvut.fit.soukatom.entity.User;
import cz.cvut.fit.soukatom.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Profile("!test")
public class DemoRunner implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoRunner(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@pujcovna.cz")) {
            User admin = new User(
                    "Admin",
                    "Admin",
                    LocalDate.of(1990, 1, 1),
                    "+420123456789",
                    "admin@pujcovna.cz",
                    passwordEncoder.encode("admin123")
            );
            admin.setRole(User.UserRole.ROLE_ADMIN);
            userRepository.save(admin);
            System.out.println("Výchozí admin vytvořen: admin@pujcovna.cz / admin123");
        }
    }
}
