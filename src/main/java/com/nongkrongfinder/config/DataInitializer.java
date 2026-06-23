package com.nongkrongfinder.config;

import com.nongkrongfinder.entity.User;
import com.nongkrongfinder.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initUsers(UserRepository userRepository) {
        return args -> {
            if (userRepository.findByEmail("user@example.com") == null) {
                User user = new User();
                user.setNama("Pengguna Biasa");
                user.setEmail("user@example.com");
                user.setPassword("user123");
                user.setRole("USER");
                userRepository.save(user);
            }

            if (userRepository.findByEmail("admin@example.com") == null) {
                User admin = new User();
                admin.setNama("Administrator");
                admin.setEmail("admin@example.com");
                admin.setPassword("admin123");
                admin.setRole("ADMIN");
                userRepository.save(admin);
            }
        };
    }
}
