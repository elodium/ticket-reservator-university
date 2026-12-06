package org.example.ticketreservator.auth;

import java.util.Optional;

import org.example.ticketreservator.security.TokenService;
import org.example.ticketreservator.user.User;
import org.example.ticketreservator.user.UserRepository;
import org.example.ticketreservator.user.UserRole;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private static final String EMAIL = "client@test.com";
    private static final String PASSWORD = "password123";
    private static final String PASSWORD_HASH = "hashed-password";
    private static final String TOKEN = "jwt-token";

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
    private final UserDetailsService userDetailsService = mock(UserDetailsService.class);
    private final TokenService tokenService = mock(TokenService.class);

    private final AuthService authService = new AuthService(
            userRepository, passwordEncoder, authenticationManager, userDetailsService, tokenService);

    @Test
    void registersNewUserAsClientWithHashedPassword() {
        UserDetails userDetails = mock(UserDetails.class);
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD_HASH);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(userDetails);
        when(tokenService.generateToken(userDetails)).thenReturn(TOKEN);

        AuthResponse response = authService.register(new RegisterRequest(EMAIL, PASSWORD));

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUser.capture());
        assertThat(savedUser.getValue().getPassword()).isEqualTo(PASSWORD_HASH);
        assertThat(savedUser.getValue().getRole()).isEqualTo(UserRole.CLIENT);
        assertThat(response).isEqualTo(new AuthResponse(TOKEN, EMAIL, "CLIENT"));
    }

    @Test
    void normalizesEmailBeforeRegistration() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("  Client@Test.COM ", PASSWORD)))
                .isInstanceOf(EmailAlreadyRegisteredException.class);
    }

    @Test
    void rejectsRegistrationWhenEmailIsAlreadyTaken() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest(EMAIL, PASSWORD)))
                .isInstanceOf(EmailAlreadyRegisteredException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void returnsTokenAndRoleOfUserOnLogin() {
        UserDetails userDetails = mock(UserDetails.class);
        User admin = new User(EMAIL, PASSWORD_HASH, UserRole.ADMIN);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(admin));
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(userDetails);
        when(tokenService.generateToken(userDetails)).thenReturn(TOKEN);

        AuthResponse response = authService.login(new LoginRequest(EMAIL, PASSWORD));

        assertThat(response).isEqualTo(new AuthResponse(TOKEN, EMAIL, "ADMIN"));
    }

    @Test
    void doesNotIssueTokenWhenPasswordIsWrong() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(new LoginRequest(EMAIL, "wrong-password")))
                .isInstanceOf(BadCredentialsException.class);

        verify(tokenService, never()).generateToken(any());
    }
}
