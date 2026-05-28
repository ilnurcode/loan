package ru.ilnur.loan.application.service.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ilnur.loan.application.dto.auth.LoginRequest;
import ru.ilnur.loan.application.dto.auth.RefreshTokenRequest;
import ru.ilnur.loan.application.dto.auth.TokenResponse;
import ru.ilnur.loan.application.entity.auth.AppUser;
import ru.ilnur.loan.application.repository.auth.AppUserRepository;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;
    private final AppUserRepository appUserRepository;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService,
            RefreshTokenService refreshTokenService,
            AppUserRepository appUserRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenService = refreshTokenService;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        AppUser appUser = findUser(authentication.getName());
        return issueTokens(appUser);
    }

    @Transactional
    public TokenResponse refresh(RefreshTokenRequest request) {
        RefreshTokenService.RefreshTokenRotation rotation = refreshTokenService.rotate(request.refreshToken());
        String accessToken = jwtTokenService.createAccessToken(rotation.appUser().getUsername());
        return new TokenResponse(
                accessToken,
                rotation.token(),
                "Bearer",
                jwtTokenService.accessTokenExpiresInSeconds(),
                rotation.expiresAt()
        );
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revoke(request.refreshToken());
    }

    private TokenResponse issueTokens(AppUser appUser) {
        String accessToken = jwtTokenService.createAccessToken(appUser.getUsername());
        RefreshTokenService.IssuedRefreshToken refreshToken = refreshTokenService.issue(appUser);
        return new TokenResponse(
                accessToken,
                refreshToken.token(),
                "Bearer",
                jwtTokenService.accessTokenExpiresInSeconds(),
                refreshToken.expiresAt()
        );
    }

    private AppUser findUser(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}