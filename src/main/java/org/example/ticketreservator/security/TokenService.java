package org.example.ticketreservator.security;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * Abstraction over access tokens. Classes that need tokens (AuthService,
 * JwtAuthenticationFilter) depend on this interface, not on the JWT library.
 */
public interface TokenService {

    String generateToken(UserDetails userDetails);

    String extractUsername(String token);

    boolean isTokenValid(String token, UserDetails userDetails);
}
