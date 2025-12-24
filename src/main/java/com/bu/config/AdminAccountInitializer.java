package com.bu.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.bu.entity.User;
import com.bu.repository.RepoUser;

@Configuration
public class AdminAccountInitializer {

    @Bean
    public CommandLineRunner createAdminIfNotExists(RepoUser userRepo) {
        return args -> {
            if (userRepo.findByUsername("admin") == null) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("11");
                admin.setRole("ADMIN");

                userRepo.save(admin);
                System.out.println("✅ admin 계정 자동생성");
            }
        };
    }
}
