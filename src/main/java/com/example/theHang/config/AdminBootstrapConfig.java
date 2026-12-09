package com.example.theHang.config;

import com.example.theHang.model.Role;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.example.theHang.model.UserProfile;
import com.example.theHang.repository.UserRepository;
import com.example.theHang.service.RoleService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@EnableConfigurationProperties(AdminBootstrapProperties.class)
public class AdminBootstrapConfig {

    @Bean
    @Transactional
    public ApplicationRunner bootstrapAdmin(
            AdminBootstrapProperties props,
            UserRepository userRepository,
            RoleService roleService
    ) {
        return args -> {
            if (!props.enabled() || props.nickname() == null || props.nickname().isBlank()) {
                return;
            }

            if (userRepository.countByRole(Role.ADMIN) >= RoleService.MAX_ADMINS) {
                return;
            }

            UserProfile admin = userRepository.findByNickname(props.nickname())
                    .orElseGet(() -> {
                        UserProfile created = new UserProfile();
                        created.setNickname(props.nickname());
                        created.setAvatarColour(props.avatarColour());
                        created.setPerm(true);
                        created.setRole(Role.USER);
                        return userRepository.save(created);
                    });

            roleService.assignRole(admin.getId(), Role.ADMIN);
        };
    }
}
