package com.ashokit.usermanagementsystem.config;

import com.ashokit.usermanagementsystem.entity.Counsellor;
import com.ashokit.usermanagementsystem.repository.CounsellorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Optional development seeder. Disabled by default - it only creates a
 * counsellor account when BOTH environment variables are set:
 *
 *   SEED_COUNSELLOR_EMAIL    e.g. venkatesh@example.com
 *   SEED_COUNSELLOR_PASSWORD e.g. Venky@314
 *   SEED_COUNSELLOR_NAME     (optional, defaults to "Seed Counsellor")
 *   SEED_COUNSELLOR_PHONE    (optional, defaults to "9876543210")
 *
 * The password is BCrypt-hashed via PasswordEncoder - never stored in plain text.
 * If an account with the email already exists, the seeder does nothing.
 */
@Slf4j
@Component
public class DataSeeder implements ApplicationRunner {

    private final CounsellorRepository counsellorRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${SEED_COUNSELLOR_EMAIL:}")
    private String seedEmail;

    @Value("${SEED_COUNSELLOR_PASSWORD:}")
    private String seedPassword;

    @Value("${SEED_COUNSELLOR_NAME:Seed Counsellor}")
    private String seedName;

    @Value("${SEED_COUNSELLOR_PHONE:9876543210}")
    private String seedPhone;

    @Value("${SEED_ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${SEED_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Value("${SEED_ADMIN_NAME:Portal Admin}")
    private String adminName;

    @Value("${SEED_ADMIN_PHONE:9876543210}")
    private String adminPhone;

    public DataSeeder(CounsellorRepository counsellorRepository, PasswordEncoder passwordEncoder) {
        this.counsellorRepository = counsellorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedAdmin();
        seedCounsellor();
    }

    private void seedAdmin() {
        if (adminEmail == null || adminEmail.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {
            return; // admin seeding disabled
        }
        String email = adminEmail.trim().toLowerCase();
        if (counsellorRepository.existsByEmailIgnoreCase(email)) {
            log.info("Seed admin {} already exists - skipping.", email);
            return;
        }
        Counsellor admin = new Counsellor();
        admin.setName(adminName);
        admin.setEmail(email);
        admin.setPhone(adminPhone);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setStatus(Counsellor.AccountStatus.ACTIVE.name());
        admin.setRole(Counsellor.UserRole.ADMIN.name());
        counsellorRepository.save(admin);
        log.info("Seed admin account created for {}", email);
    }

    private void seedCounsellor() {
        if (seedEmail == null || seedEmail.isBlank()
                || seedPassword == null || seedPassword.isBlank()) {
            return; // seeding disabled
        }

        String email = seedEmail.trim().toLowerCase();
        if (counsellorRepository.existsByEmailIgnoreCase(email)) {
            log.info("Seed counsellor {} already exists - skipping.", email);
            return;
        }

        Counsellor counsellor = new Counsellor();
        counsellor.setName(seedName);
        counsellor.setEmail(email);
        counsellor.setPhone(seedPhone);
        counsellor.setPassword(passwordEncoder.encode(seedPassword));
        counsellor.setStatus(Counsellor.AccountStatus.ACTIVE.name());
        counsellor.setRole(Counsellor.UserRole.COUNSELLOR.name());
        counsellorRepository.save(counsellor);

        log.info("Seed counsellor account created for {}", email);
    }
}
