package com.example.pract;

import com.example.pract.model.Role;
import com.example.pract.model.User;
import com.example.pract.repository.RoleRepository;
import com.example.pract.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@SpringBootApplication
public class PractApplication {
    public static void main(String[] args) {
        SpringApplication.run(PractApplication.class, args);
    }
    @Bean
    CommandLineRunner initData(RoleRepository roleRepo,
                               UserRepository userRepo,
                               PasswordEncoder encoder) {
        return args -> {

            Role adminRole = roleRepo.findByName("ROLE_ADMIN")
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setName("ROLE_ADMIN");
                        return roleRepo.save(r);
                    });

            Role managerRole = roleRepo.findByName("ROLE_MANAGER")
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setName("ROLE_MANAGER");
                        return roleRepo.save(r);
                    });

            Role userRole = roleRepo.findByName("ROLE_USER")
                    .orElseGet(() -> {
                        Role r = new Role();
                        r.setName("ROLE_USER");
                        return roleRepo.save(r);
                    });
            if (userRepo.findByUsername("admin").isEmpty()) {
                User a = new User();
                a.setUsername("admin");
                a.setPassword(encoder.encode("admin123"));
                a.setEmail("admin@example.com");      // <-- ВАЖНО// если есть поле enabled
                a.setRoles(Set.of(adminRole, userRole));
                userRepo.save(a);
            }

            if (userRepo.findByUsername("manager").isEmpty()) {
                User m = new User();
                m.setUsername("manager");
                m.setPassword(encoder.encode("manager123"));
                m.setEmail("manager@example.com");    // <-- ВАЖНО
                m.setRoles(Set.of(managerRole, userRole));
                userRepo.save(m);
            }
        };
    }
}
