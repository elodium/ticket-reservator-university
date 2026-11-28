package org.example.ticketreservator.film;

import java.net.URI;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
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
class FilmApiIntegrationTest {

    private static final String FILMS = "/api/films";

    private static final String VALID_FILM = """
            {"title":"Arrival","description":"First contact","durationMinutes":116,"genre":"Science fiction"}
            """;

    @TempDir
    static Path databaseDirectory;

    @Autowired
    MockMvc mvc;

    @Autowired
    FilmRepository repository;

    @BeforeEach
    void clearFilms() {
        repository.deleteAll();
    }

    @DynamicPropertySource
    static void useTemporaryDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + databaseDirectory.resolve("films.db"));
    }

    @Test
    void createsReadsUpdatesAndDeletesFilmInSqlite() throws Exception {
        mvc.perform(get(FILMS))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        String location = mvc.perform(post(FILMS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_FILM))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getHeader("Location");
        String filmPath = URI.create(location).getPath();

        mvc.perform(get(FILMS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Arrival"));
        mvc.perform(get(filmPath))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durationMinutes").value(116));

        mvc.perform(put(filmPath)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Alien","description":"Distress signal","durationMinutes":117,"genre":"Horror"}
                                """))
                .andExpect(status().isOk());
        mvc.perform(get(filmPath))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Alien"))
                .andExpect(jsonPath("$.description").value("Distress signal"))
                .andExpect(jsonPath("$.durationMinutes").value(117))
                .andExpect(jsonPath("$.genre").value("Horror"));

        mvc.perform(delete(filmPath)).andExpect(status().isNoContent());
        mvc.perform(get(filmPath)).andExpect(status().isNotFound());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidFilms")
    void rejectsInvalidFilmOnCreate(String scenario, String body) throws Exception {
        mvc.perform(post(FILMS).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        mvc.perform(get(FILMS))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidFilms")
    void rejectsInvalidFilmOnUpdate(String scenario, String body) throws Exception {
        Film film = repository.save(new Film("Original", "Original description", 90, "Drama"));
        String filmPath = FILMS + "/" + film.getId();

        mvc.perform(put(filmPath).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        mvc.perform(get(filmPath))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Original"))
                .andExpect(jsonPath("$.description").value("Original description"))
                .andExpect(jsonPath("$.durationMinutes").value(90))
                .andExpect(jsonPath("$.genre").value("Drama"));
    }

    private static Stream<Arguments> invalidFilms() {
        return Stream.of(
                Arguments.of("blank title", VALID_FILM.replace("Arrival", "   ")),
                Arguments.of("blank description", VALID_FILM.replace("First contact", "")),
                Arguments.of("blank genre", VALID_FILM.replace("Science fiction", "   ")),
                Arguments.of("title longer than 255 characters", VALID_FILM.replace("Arrival", "a".repeat(256))),
                Arguments.of("genre longer than 255 characters",
                        VALID_FILM.replace("Science fiction", "a".repeat(256))),
                Arguments.of("zero duration", VALID_FILM.replace("116", "0")),
                Arguments.of("negative duration", VALID_FILM.replace("116", "-1")),
                Arguments.of("missing duration", VALID_FILM.replace("\"durationMinutes\":116,", "")),
                Arguments.of("missing title", VALID_FILM.replace("\"title\":\"Arrival\",", ""))
        );
    }
}
