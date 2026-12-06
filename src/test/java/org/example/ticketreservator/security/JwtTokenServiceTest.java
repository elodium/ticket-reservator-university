package org.example.ticketreservator.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenServiceTest {

    private static final String SECRET = Base64.getEncoder()
            .encodeToString("test-secret-key-with-at-least-32-bytes".getBytes(StandardCharsets.UTF_8));
    private static final long ONE_HOUR_MILLIS = 3_600_000;

    private final JwtTokenService tokenService = new JwtTokenService(SECRET, ONE_HOUR_MILLIS);

    @Test
    void generatedTokenContainsUsername() {
        String token = tokenService.generateToken(user("client@test.com"));

        assertThat(tokenService.extractUsername(token)).isEqualTo("client@test.com");
    }

    @Test
    void tokenIsValidOnlyForItsOwner() {
        String token = tokenService.generateToken(user("client@test.com"));

        assertThat(tokenService.isTokenValid(token, user("client@test.com"))).isTrue();
        assertThat(tokenService.isTokenValid(token, user("other@test.com"))).isFalse();
    }

    @Test
    void rejectsExpiredToken() {
        JwtTokenService expiredTokenService = new JwtTokenService(SECRET, -1_000);
        String token = expiredTokenService.generateToken(user("client@test.com"));

        assertThatThrownBy(() -> tokenService.extractUsername(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void rejectsTokenSignedWithDifferentKey() {
        String otherSecret = Base64.getEncoder()
                .encodeToString("another-secret-key-with-32-bytes-or-more".getBytes(StandardCharsets.UTF_8));
        String foreignToken = new JwtTokenService(otherSecret, ONE_HOUR_MILLIS)
                .generateToken(user("client@test.com"));

        assertThatThrownBy(() -> tokenService.extractUsername(foreignToken))
                .isInstanceOf(JwtException.class);
    }

    private static UserDetails user(String email) {
        return User.withUsername(email).password("unused").roles("CLIENT").build();
    }
}
