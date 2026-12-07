package com.malisamaj.tournament.service;

import com.malisamaj.tournament.dto.AuthDtos.AuthResponse;
import com.malisamaj.tournament.dto.AuthDtos.LoginRequest;
import com.malisamaj.tournament.entity.Player;
import com.malisamaj.tournament.entity.Role;
import com.malisamaj.tournament.entity.User;
import com.malisamaj.tournament.repository.PlayerRepository;
import com.malisamaj.tournament.repository.UserRepository;
import com.malisamaj.tournament.security.JwtService;
import com.malisamaj.tournament.security.LoginAttemptService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttempts;
    /** Used so that an unknown username takes as long to reject as a wrong password. */
    private final String dummyHash;

    public AuthService(UserRepository userRepository, PlayerRepository playerRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService,
                       LoginAttemptService loginAttempts) {
        this.userRepository = userRepository;
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginAttempts = loginAttempts;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    /**
     * @param expectedRole PLAYER for /api/auth/login, ADMIN for /api/auth/admin/login.
     *                     An account of the other kind is rejected with the same generic error.
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request, Role expectedRole) {
        String username = request.username().trim();
        loginAttempts.checkAllowed(username);

        User user = userRepository.findByUsername(username).orElse(null);
        String hash = user != null ? user.getPasswordHash() : dummyHash;
        boolean passwordOk = passwordEncoder.matches(request.password(), hash);

        if (user == null || !passwordOk || !user.isEnabled() || user.getRole() != expectedRole) {
            loginAttempts.recordFailure(username);
            throw new BadCredentialsException("Invalid credentials");
        }
        loginAttempts.recordSuccess(username);
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse toResponse(User user) {
        String name = user.getUsername();
        if (user.getRole() == Role.PLAYER) {
            name = playerRepository.findByUserId(user.getId()).map(Player::getFullName).orElse(name);
        }
        return new AuthResponse(jwtService.generateToken(user), user.getRole().name(), user.getUsername(), name);
    }
}
