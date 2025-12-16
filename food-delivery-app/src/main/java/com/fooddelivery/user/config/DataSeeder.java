package com.fooddelivery.user.config;

import com.fooddelivery.user.entity.Role;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.entity.UserRole;
import com.fooddelivery.user.repository.RoleRepository;
import com.fooddelivery.user.repository.UserRepository;
import com.fooddelivery.user.repository.UserRoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedInitialUsers(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            Role customerRole = roleRepository.findByNames("CUSTOMER")
                    .orElseGet(() -> roleRepository.save(new Role(null, "CUSTOMER")));

            Role adminRole = roleRepository.findByNames("ADMIN")
                    .orElseGet(() -> roleRepository.save(new Role(null, "ADMIN")));

            User user = userRepository.findByEmail("user@mail.com")
                    .orElseGet(() -> userRepository.save(
                            User.builder()
                                    .email("user@mail.com")
                                    .password(passwordEncoder.encode("password123"))
                                    .enabled(true)
                                    .locked(false)
                                    .createdAt(LocalDateTime.now())
                                    .build()
                    ));

            boolean roleExists = userRoleRepository
                    .existsByUserAndRole(user, customerRole);

            if (!roleExists) {
                userRoleRepository.save(
                        new UserRole(null, user, customerRole)
                );
            }

            System.out.println("✅ User, roles, and mappings seeded");
        };
    }
}
