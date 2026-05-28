package ru.ilnur.loan.application.repository.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ilnur.loan.application.entity.auth.AppUser;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);
}