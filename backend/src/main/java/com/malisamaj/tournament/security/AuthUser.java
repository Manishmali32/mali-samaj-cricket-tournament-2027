package com.malisamaj.tournament.security;

import com.malisamaj.tournament.entity.Role;

/** The authenticated user stored in the Spring Security context for each request. */
public record AuthUser(Long id, String username, Role role) {
}
