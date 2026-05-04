package com.library.library_management_system.config;

import com.library.library_management_system.model.Role;
import com.library.library_management_system.model.User;
import com.library.library_management_system.repository.RoleRepository;
import com.library.library_management_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {


        Role adminRole = getOrCreateRole("ROLE_ADMIN");
        Role librarianRole = getOrCreateRole("ROLE_LIBRARIAN");

        User admin = getOrCreateUser("admin", "admin", adminRole);
        User librarian = getOrCreateUser("lib", "lib", librarianRole);


    }

    private Role getOrCreateRole(String name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name)));
    }

    private User getOrCreateUser(String username, String password, Role role) {
        return userRepository.findByUsername(username)
                .orElseGet(() -> {
                    User user = new User();
                    user.setUsername(username);
                    user.setPassword(passwordEncoder.encode(password));
                    user.setRoles(Set.of(role));
                    return userRepository.save(user);
                });
    }
}
