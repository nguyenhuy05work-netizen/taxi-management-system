package com.example.qltaxi.common.config;

import com.example.qltaxi.user.Role;
import com.example.qltaxi.user.User;
import com.example.qltaxi.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class AuthBootstrap implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AuthBootstrap.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        ensureAdminAccount();
        migratePlaintextPasswordsToBcrypt();
    }

    private void ensureAdminAccount() {
        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            admin = new User();
            admin.setUsername("admin");
           
            admin.setPhone("0900000000");
            
            admin.setRole(Role.ADMIN);
            admin.setPassword(passwordEncoder.encode("admin123"));
            userRepository.save(admin);
            log.info("AuthBootstrap: created admin/admin123");
            return;
        }

        boolean matches = false;
        try {
            matches = passwordEncoder.matches("admin123", admin.getPassword());
        } catch (Exception ignored) {
            matches = false;
        }

        boolean needUpdate = !matches || admin.getRole() != Role.ADMIN;
        if (!needUpdate) {
            log.info("AuthBootstrap: admin exists and matches admin123");
            return;
        }

        admin.setRole(Role.ADMIN);
        admin.setPhone(admin.getPhone() != null && !admin.getPhone().isBlank() ? admin.getPhone() : "0900000000");
        admin.setPassword(passwordEncoder.encode("admin123"));
        userRepository.save(admin);
        log.info("AuthBootstrap: updated admin password to admin123 (and role=ADMIN)");
    }

    private void migratePlaintextPasswordsToBcrypt() {
        List<User> users = userRepository.findAll();
        int migrated = 0;
        for (User u : users) {
            String current = u.getPassword();
            if (current == null || current.isBlank() || looksLikeBcrypt(current)) {
                continue;
            }
            u.setPassword(passwordEncoder.encode(current));
            userRepository.save(u);
            migrated++;
        }
        log.info("AuthBootstrap: migrated {} plaintext passwords to BCrypt", migrated);
    }

    private static boolean looksLikeBcrypt(String encoded) {
        String s = encoded.trim();
        if (s.startsWith("{bcrypt}")) {
            s = s.substring("{bcrypt}".length());
        }
        return s.startsWith("$2a$") || s.startsWith("$2b$") || s.startsWith("$2y$");
    }
}

