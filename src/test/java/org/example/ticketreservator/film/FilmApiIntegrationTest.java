
package org.example.ticketreservator.film;

import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class FilmApiIntegrationTest {

    private static final String FILMS = "/api/films";
    private static final String AUTH = "/api/auth";
    private static final String CLIENT_EMAIL = "client@test.com";
    private static final String ADMIN_EMAIL = "admin@test.com";
    private static final String PASSWORD = "Password123";

    private static final String VALID_FILM = """
            {"title":"Arrival","description":"First contact","durationMinutes":116,"genre":"Science fiction"}
            """;

    @TempDir
    static Path databaseDirectory;

    @Autowired
    MockMvc mvc;

    @Autowired
    FilmRepository filmRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    private String clientToken;
    private String adminToken;

    @DynamicPropertySource
    static void useTemporaryDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + databaseDirectory.resolve("films.db"));
    }

    @BeforeEach
    void setUp() throws Exception {
        filmRepository.deleteAll();
        userRepository.deleteAll();

        mvc.perform(post(AUTH + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"client@test.com","password":"Password123"}
                                """))
                .andExpect(status().isCreated());

        clientToken = login(CLIENT_EMAIL, PASSWORD);

        userRepository.save(new User(
                ADMIN_EMAIL,
                passwordEncoder.encode(PASSWORD),
                UserRole.ADMIN
        ));

        adminToken = login(ADMIN_EMAIL, PASSWORD);
    }


    @Test
    void rejectsAnonymousUserFromGettingFilms() throws Exception {
        mvc.perform(get(FILMS))
                .andExpect(status().isUnauthorized());

        mvc.perform(get(FILMS + "/1"))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void allowsClientToGetFilms() throws Exception {
        filmRepository.save(new Film("Arrival", "First contact", 116, "Science fiction"));

        mvc.perform(get(FILMS)
                        .header("Authorization", bearer(clientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Arrival"));
    }


    @Test
    void allowsClientToGetFilmById() throws Exception {
        Film film = filmRepository.save(
                new Film("Arrival", "First contact", 116, "Science fiction"));

        mvc.perform(get(FILMS + "/" + film.getId())
                        .header("Authorization", bearer(clientToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Arrival"));
    }


    @Test
    void rejectsClientFromCreatingFilm() throws Exception {
        mvc.perform(post(FILMS)
                        .header("Authorization", bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_FILM))
                .andExpect(status().isForbidden());
    }


    @Test
    void rejectsClientFromUpdatingFilm() throws Exception {
        Film film = filmRepository.save(
                new Film("Original", "Original description", 90, "Drama"));

        mvc.perform(put(FILMS + "/" + film.getId())
                        .header("Authorization", bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_FILM))
                .andExpect(status().isForbidden());
    }


    @Test
    void rejectsClientFromDeletingFilm() throws Exception {
        Film film = filmRepository.save(
                new Film("Original", "Original description", 90, "Drama"));

        mvc.perform(delete(FILMS + "/" + film.getId())
                        .header("Authorization", bearer(clientToken)))
                .andExpect(status().isForbidden());
    }


    @Test
    void allowsAdminToCreateFilm() throws Exception {
        mvc.perform(post(FILMS)
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_FILM))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Arrival"));
    }


    @Test
    void allowsAdminToGetFilms() throws Exception {
        filmRepository.save(new Film("Arrival", "First contact", 116, "Science fiction"));

        mvc.perform(get(FILMS)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Arrival"));
    }


    @Test
    void allowsAdminToUpdateFilm() throws Exception {
        Film film = filmRepository.save(
                new Film("Original", "Original description", 90, "Drama"));

        mvc.perform(put(FILMS + "/" + film.getId())
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Alien","description":"Distress signal","durationMinutes":117,"genre":"Horror"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Alien"))
                .andExpect(jsonPath("$.description").value("Distress signal"))
                .andExpect(jsonPath("$.durationMinutes").value(117))
                .andExpect(jsonPath("$.genre").value("Horror"));
    }


    @Test
    void allowsAdminToDeleteFilm() throws Exception {
        Film film = filmRepository.save(
                new Film("Original", "Original description", 90, "Drama"));

        mvc.perform(delete(FILMS + "/" + film.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNoContent());

        mvc.perform(get(FILMS + "/" + film.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNotFound());
    }


    @Test
    void rejectsAdminFromCreatingFilmWithInvalidData() throws Exception {
        mvc.perform(post(FILMS)
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" ","description":"Description","durationMinutes":90,"genre":"Drama"}
                                """))
                .andExpect(status().isBadRequest());
    }


    @Test
    void rejectsAdminFromUpdatingFilmWithInvalidData() throws Exception {
        Film film = filmRepository.save(
                new Film("Original", "Original description", 90, "Drama"));

        mvc.perform(put(FILMS + "/" + film.getId())
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":" ","description":"Description","durationMinutes":90,"genre":"Drama"}
                                """))
                .andExpect(status().isBadRequest());

        mvc.perform(get(FILMS + "/" + film.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Original"));
    }


    @Test
    void returnsNotFoundWhenAdminGetsNonexistentFilm() throws Exception {
        mvc.perform(get(FILMS + "/99999")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNotFound());
    }


    @Test
    void returnsNotFoundWhenAdminUpdatesNonexistentFilm() throws Exception {
        mvc.perform(put(FILMS + "/99999")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_FILM))
                .andExpect(status().isNotFound());
    }


    @Test
    void returnsNotFoundWhenAdminDeletesNonexistentFilm() throws Exception {
        mvc.perform(delete(FILMS + "/99999")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNotFound());
    }

    private String login(String email, String password) throws Exception {
        String response = mvc.perform(post(AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Matcher matcher = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(response);

        if (!matcher.find()) {
            throw new IllegalStateException("JWT token not found in login response");
        }

        return matcher.group(1);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
