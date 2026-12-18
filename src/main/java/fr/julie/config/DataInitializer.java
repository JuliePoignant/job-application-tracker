package fr.julie.config;

import fr.julie.AppUser;
import fr.julie.Role;
import fr.julie.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        repository.findByUsername("admin")
                .orElseGet(() ->
                        repository.save(new AppUser("admin", passwordEncoder.encode("admin123"), Role.ADMIN))
                );

        repository.findByUsername("user")
                .orElseGet(() ->
                        repository.save(new AppUser("user", passwordEncoder.encode("user123"), Role.USER))
                );
    }
}
