package ru.ilnur.loan.application.repository.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ilnur.loan.application.entity.auth.RefreshToken;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);
}