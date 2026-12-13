package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Product;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RoleRepository roleRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_EMAIL:demo.admin@example.com}") String adminEmail,
            @Value("${ADMIN_PASSWORD:DemoAdmin26!Lab}") String adminPassword
    ) {
        return args -> {
            Role userRole = roleRepository.findByNameIgnoreCase("USER")
                    .orElseGet(() -> roleRepository.save(new Role("USER")));
            Role adminRole = roleRepository.findByNameIgnoreCase("ADMIN")
                    .orElseGet(() -> roleRepository.save(new Role("ADMIN")));

            User admin = userRepository.findByEmailIgnoreCase(adminEmail)
                    .orElseGet(() -> userRepository.save(User.builder()
                            .username("demo_admin")
                            .email(adminEmail.toLowerCase())
                            .fullName("Demo Admin")
                            .password(passwordEncoder.encode(adminPassword))
                            .images("/images/avatar-default.svg")
                            .role(adminRole)
                            .enabled(true)
                            .build()));

            User user01 = userRepository.findByUsernameIgnoreCase("demo_user")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .username("demo_user")
                            .email("demo.user@example.com")
                            .fullName("Demo User")
                            .password(passwordEncoder.encode("DemoUser26!Lab"))
                            .images("/images/user.svg")
                            .role(userRole)
                            .enabled(true)
                            .build()));

            if (productRepository.count() == 0) {
                productRepository.save(Product.builder()
                        .name("Laptop Dell XPS 13")
                        .description("Ultrabook mỏng nhẹ cấu hình cao")
                        .price(new BigDecimal("28500000"))
                        .quantity(10)
                        .imageUrl("/images/product-default.svg")
                        .user(admin)
                        .build());

                productRepository.save(Product.builder()
                        .name("Bàn phím cơ Keychron K2")
                        .description("Bàn phím cơ không dây Bluetooth")
                        .price(new BigDecimal("1950000"))
                        .quantity(25)
                        .imageUrl("/images/product-default.svg")
                        .user(user01)
                        .build());

                productRepository.save(Product.builder()
                        .name("Chuột Logitech MX Master 3S")
                        .description("Chuột công thái học dành cho lập trình viên")
                        .price(new BigDecimal("2490000"))
                        .quantity(15)
                        .imageUrl("/images/product-default.svg")
                        .user(user01)
                        .build());
            }
        };
    }
}
