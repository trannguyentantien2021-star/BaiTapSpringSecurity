package vn.iotstar;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@SpringBootApplication
public class Springboot19Application {

    public static void main(String[] args) {
        SpringApplication.run(Springboot19Application.class, args);
    }

    @Bean
    CommandLineRunner init(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            Role userRole = roleRepository
                    .findByName("ROLE_USER")
                    .orElseGet(() ->
                            roleRepository.save(
                                    Role.builder()
                                            .name("ROLE_USER")
                                            .build()
                            )
                    );

            Role adminRole = roleRepository
                    .findByName("ROLE_ADMIN")
                    .orElseGet(() ->
                            roleRepository.save(
                                    Role.builder()
                                            .name("ROLE_ADMIN")
                                            .build()
                            )
                    );

            if (userRepository.findByUsername("demo_user").isEmpty()) {
                User user = User.builder()
                        .username("demo_user")
                        .email("demo.user@example.com")
                        .password(passwordEncoder.encode("DemoUser26!Lab"))
                        .fullName("Demo User")
                        .images("/images/user.svg")
                        .role(userRole)
                        .enabled(true)
                        .build();

                userRepository.save(user);
            }

            if (userRepository.findByUsername("demo_admin").isEmpty()) {
                User admin = User.builder()
                        .username("demo_admin")
                        .email("demo.admin@example.com")
                        .password(passwordEncoder.encode("DemoAdmin26!Lab"))
                        .fullName("Demo Admin")
                        .images("/images/avatar-default.svg")
                        .role(adminRole)
                        .enabled(true)
                        .build();

                userRepository.save(admin);
            }
        };
    }
}
