package com.sliit.feedback.config;

import com.sliit.feedback.domain.user.UserRole;
import com.sliit.feedback.repository.UserRepository;
import com.sliit.feedback.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Creates optional initial staff accounts only when private local settings provide them. */
@Component
public class BootstrapAccountInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(BootstrapAccountInitializer.class);
    private final AuthService authService;
    private final UserRepository users;
    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;
    private final String deanName;
    private final String deanEmail;
    private final String deanPassword;

    /** Receives bootstrap account values from environment-backed properties.
     * @param authService service used to create configured accounts
     * @param users repository used to check whether accounts already exist
     * @param adminName display name for the optional Administrator account
     * @param adminEmail email for the optional Administrator account
     * @param adminPassword password for the optional Administrator account
     * @param deanName display name for the optional Dean account
     * @param deanEmail email for the optional Dean account
     * @param deanPassword password for the optional Dean account
     */
    public BootstrapAccountInitializer(AuthService authService, UserRepository users,
            @Value("${feedback.bootstrap.admin-name:System Administrator}") String adminName,
            @Value("${feedback.bootstrap.admin-email:}") String adminEmail,
            @Value("${feedback.bootstrap.admin-password:}") String adminPassword,
            @Value("${feedback.bootstrap.dean-name:Dean}") String deanName,
            @Value("${feedback.bootstrap.dean-email:}") String deanEmail,
            @Value("${feedback.bootstrap.dean-password:}") String deanPassword) {
        this.authService = authService;
        this.users = users;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.deanName = deanName;
        this.deanEmail = deanEmail;
        this.deanPassword = deanPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        createIfConfigured(UserRole.ADMINISTRATOR, adminName, adminEmail, adminPassword);
        createIfConfigured(UserRole.DEAN, deanName, deanEmail, deanPassword);
    }

    private void createIfConfigured(UserRole role, String name, String email, String password) {
        if (email.isBlank() && password.isBlank()) return;
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalStateException("Both bootstrap email and password must be configured for " + role);
        }
        if (users.findByEmail(email) == null) {
            authService.createAccount(role, name, email, password);
            log.info("Created configured bootstrap account for role {}", role);
        }
    }
}
