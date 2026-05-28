package ru.ilnur.loan.application.service.auth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ilnur.loan.application.config.auth.JwtProperties;
import ru.ilnur.loan.application.entity.auth.AppUser;
import ru.ilnur.loan.application.entity.auth.RefreshToken;
import ru.ilnur.loan.application.exception.auth.InvalidRefreshTokenException;
import ru.ilnur.loan.application.repository.auth.RefreshTokenRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 64;

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, JwtProperties jwtProperties) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public IssuedRefreshToken issue(AppUser appUser) {
        String rawToken = generateToken();
        Instant expiresAt = Instant.now().plusSeconds(refreshTokenExpiresInSeconds());

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(appUser);
        refreshToken.setTokenHash(hash(rawToken));
        refreshToken.setExpiresAt(expiresAt);
        refreshTokenRepository.save(refreshToken);

        return new IssuedRefreshToken(rawToken, expiresAt);
    }

    @Transactional
    public RefreshTokenRotation rotate(String rawToken) {
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(hash(rawToken))
                .orElseThrow(InvalidRefreshTokenException::new);

        if (storedToken.isRevoked() || storedToken.isExpired()) {
            if (!storedToken.isRevoked()) {
                storedToken.revoke();
            }
            throw new InvalidRefreshTokenException();
        }

        storedToken.revoke();
        IssuedRefreshToken issuedToken = issue(storedToken.getUser());
        return new RefreshTokenRotation(storedToken.getUser(), issuedToken.token(), issuedToken.expiresAt());
    }

    @Transactional
    public void revoke(String rawToken) {
        refreshTokenRepository.findByTokenHash(hash(rawToken))
                .filter(token -> !token.isRevoked())
                .ifPresent(RefreshToken::revoke);
    }

    private long refreshTokenExpiresInSeconds() {
        return jwtProperties.refreshExpirationDays() * 24 * 60 * 60;
    }

    private String generateToken() {
        byte[] token = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token);
    }

    private String hash(String rawToken) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    public record IssuedRefreshToken(String token, Instant expiresAt) {
    }

    public record RefreshTokenRotation(AppUser appUser, String token, Instant expiresAt) {
    }
}