package ru.ilnur.loan.application.service.auth;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ilnur.loan.application.config.auth.AppUserProperties;
import ru.ilnur.loan.application.entity.auth.AppUser;
import ru.ilnur.loan.application.repository.auth.AppUserRepository;

@Service
public class UserBootstrapService implements ApplicationRunner {

    private final AppUserProperties appUserProperties;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserBootstrapService(
            AppUserProperties appUserProperties,
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.appUserProperties = appUserProperties;
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (appUserRepository.existsByUsername(appUserProperties.username())) {
            return;
        }

        AppUser appUser = new AppUser();
        appUser.setUsername(appUserProperties.username());
        appUser.setPasswordHash(passwordEncoder.encode(appUserProperties.password()));
        appUser.setEnabled(true);
        appUserRepository.save(appUser);
    }
}