package org.example.ticketreservator.auth;

import org.example.ticketreservator.user.User;
import org.example.ticketreservator.user.UserRepository;
import org.example.ticketreservator.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.annotation.DirtiesContext;

import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AuthIntegrationTest {

    @TempDir
    static Path tempDir;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + tempDir.resolve("auth-test.db"));
    }

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void shouldRegisterClient() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "client@test.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value("client@test.com"))
                .andExpect(jsonPath("$.role").value("CLIENT"));

        User user = userRepository.findByEmail("client@test.com").orElseThrow();

        org.junit.jupiter.api.Assertions.assertNotEquals(
                "password123",
                user.getPassword()
        );
    }

    @Test
    void shouldRejectRegistrationWithTakenEmail() throws Exception {
        registerAndGetToken("client@test.com");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "client@test.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldLoginExistingUser() throws Exception {
        userRepository.save(new User(
                "client@test.com",
                passwordEncoder.encode("password123"),
                UserRole.CLIENT
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "client@test.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.role").value("CLIENT"));
    }

    @Test
    void shouldRejectInvalidLogin() throws Exception {
        userRepository.save(new User(
                "client@test.com",
                passwordEncoder.encode("password123"),
                UserRole.CLIENT
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "client@test.com",
                                    "password": "wrongpassword"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectAnonymousUserFromFilms() throws Exception {
        mockMvc.perform(get("/api/films"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowClientToReadFilms() throws Exception {
        String token = registerAndGetToken("client@test.com");

        mockMvc.perform(get("/api/films")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectClientFromCreatingFilms() throws Exception {
        String token = registerAndGetToken("client@test.com");

        mockMvc.perform(post("/api/films")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Test film",
                                    "description": "Test description",
                                    "durationMinutes": 120,
                                    "genre": "Drama"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToCreateFilms() throws Exception {
        userRepository.save(new User(
                "admin@test.com",
                passwordEncoder.encode("password123"),
                UserRole.ADMIN
        ));

        String token = loginAndGetToken("admin@test.com");

        mockMvc.perform(post("/api/films")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Test film",
                                    "description": "Test description",
                                    "durationMinutes": 120,
                                    "genre": "Drama"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    private String registerAndGetToken(String email) throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "%s",
                                    "password": "password123"
                                }
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractToken(response);
    }

    private String loginAndGetToken(String email) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "%s",
                                    "password": "password123"
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractToken(response);
    }

    private String extractToken(String response) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("\"token\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(response);

        if (matcher.find()) {
            return matcher.group(1);
        }

        throw new IllegalStateException("Token not found in response");
    }
}
