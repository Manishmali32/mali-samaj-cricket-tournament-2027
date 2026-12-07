package com.malisamaj.tournament.security;

import com.malisamaj.tournament.entity.User;
import com.malisamaj.tournament.repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Reads "Authorization: Bearer &lt;token&gt;", checks it, and (if valid) marks the request as logged in.
 * It is created inside SecurityConfig (not a @Component) so it runs only once per request.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            Optional<Claims> claims = jwtService.parse(header.substring(7).trim());
            if (claims.isPresent()) {
                Long userId = Long.valueOf(claims.get().getSubject());
                // Load the user on every request so a disabled or deleted account stops working immediately
                // and the role always comes from the database, not from the token.
                Optional<User> user = userRepository.findById(userId).filter(User::isEnabled);
                if (user.isPresent()) {
                    User u = user.get();
                    AuthUser principal = new AuthUser(u.getId(), u.getUsername(), u.getRole());
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name())));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }
        chain.doFilter(request, response);
    }
}
