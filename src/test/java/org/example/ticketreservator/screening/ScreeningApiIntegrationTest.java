package org.example.ticketreservator.screening;

import java.nio.file.Path;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.*;
import org.example.ticketreservator.film.*;
import org.example.ticketreservator.hall.*;
import org.example.ticketreservator.reservation.ReservationStatus;
import org.example.ticketreservator.user.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ScreeningApiIntegrationTest {
    @TempDir static Path directory;
    @DynamicPropertySource
    static void db(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + directory.resolve("schedule.db"));
    }
    static final String API = "/api/screenings";
    static final String START = "2026-12-07T23:00:00";
    @Autowired MockMvc mvc;
    @Autowired FilmService films;
    @Autowired HallService halls;
    @Autowired HallRepository hallRepository;
    @Autowired ScreeningRepository repository;
    @Autowired ScreeningService service;
    @Autowired JdbcTemplate jdbc;
    @Autowired UserRepository users;
    long film;
    long hall;

    @BeforeEach
    void prepare() {
        jdbc.update("DELETE FROM reservations");
        repository.deleteAll();
        hallRepository.deleteAll();
        film = films.create(new FilmRequest("Arrival", "Film", 100, "Drama")).id();
        hall = halls.create(new HallRequest("Main")).id();
    }

    MockHttpServletRequestBuilder request(MockHttpServletRequestBuilder builder, long filmId, long hallId, String start) {
        return builder.contentType(APPLICATION_JSON).content("""
                {"filmId":%d,"hallId":%d,"startTime":"%s","technology":"IMAX","basePrice":23.50}
                """.formatted(filmId, hallId, start));
    }

    String add(long filmId, long hallId, String start) throws Exception {
        return mvc.perform(request(post(API), filmId, hallId, start)).andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void managesScreeningsAndCombinesOptionalFilters() throws Exception {
        String location = add(film, hall, START);
        long other = films.create(new FilmRequest("Solaris", "Film", 80, "Drama")).id();
        add(other, hall, "2026-12-08T00:40:00");
        add(film, hall, "2026-12-08T12:00:00");
        mvc.perform(get(location)).andExpect(jsonPath("$.endTime").value("2026-12-08T00:40:00"))
                .andExpect(jsonPath("$.technology").value("IMAX")).andExpect(jsonPath("$.basePrice").value(23.50));
        mvc.perform(get(API)).andExpect(jsonPath("$.length()").value(3));
        mvc.perform(get(API).param("date","2026-12-08")).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get(API).param("filmId", "" + film)).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get(API).param("date","2026-12-08").param("filmId","" + film))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].startTime").value("2026-12-08T12:00:00"));
        mvc.perform(request(put(location), other, hall, START)).andExpect(status().isOk())
                .andExpect(jsonPath("$.endTime").value("2026-12-08T00:20:00"));
        mvc.perform(delete("/api/films/" + other)).andExpect(status().isConflict());
        mvc.perform(delete("/api/halls/" + hall)).andExpect(status().isConflict());
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @EnumSource(ReservationStatus.class)
    @WithMockUser(roles = "ADMIN")
    void cannotDeleteScreeningWithAnyReservation(ReservationStatus status) throws Exception {
        long id = service.create(new ScreeningRequest(film, hall, LocalDateTime.parse(START),
                ScreeningTechnology.IMAX, BigDecimal.TEN)).id();
        long userId = users.save(new User(status.name() + "@test.invalid", "unused", UserRole.CLIENT)).getId();
        jdbc.update("""
                INSERT INTO reservations(user_id, screening_id, status, total_price, created_at, payment_deadline)
                VALUES (?, ?, ?, 10, '2026-12-01T10:00:00', '2099-12-01T10:15:00')
                """, userId, id, status.name());

        mvc.perform(delete(API + "/" + id)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Screening " + id + " has reservations and cannot be deleted"));
        mvc.perform(get(API + "/" + id)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT status FROM reservations WHERE screening_id = ?", String.class, id))
                .isEqualTo(status.name());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deletingMissingScreeningReturnsNotFound() throws Exception {
        mvc.perform(delete(API + "/0")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rejectsOverlapInSameHallAndRollsBackConflictingMove() throws Exception {
        add(film, hall, START);
        long other = halls.create(new HallRequest("Second")).id();
        String location = add(film, other, START);
        mvc.perform(request(post(API), film, hall, "2026-12-07T22:59:59")).andExpect(status().isConflict());
        mvc.perform(request(post(API), film, hall, "2026-12-08T00:39:59")).andExpect(status().isConflict());
        mvc.perform(request(put(location), film, hall, START)).andExpect(status().isConflict());
        mvc.perform(get(location)).andExpect(jsonPath("$.hallId").value(other));
        mvc.perform(request(put(location), film, other, START)).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void checksReferencesAndInput() throws Exception {
        mvc.perform(request(post(API), 999999, hall, START)).andExpect(status().isNotFound());
        mvc.perform(request(post(API), film, 999999, START)).andExpect(status().isNotFound());
        mvc.perform(request(put(API+"/0"), film, hall, START)).andExpect(status().isNotFound());
        mvc.perform(post(API).contentType(APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
        mvc.perform(get(API).param("date","invalid")).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientCanOnlyRead() throws Exception {
        mvc.perform(get(API)).andExpect(status().isOk());
        mvc.perform(request(post(API), film, hall, START)).andExpect(status().isForbidden());
        mvc.perform(request(put(API+"/1"), film, hall, START)).andExpect(status().isForbidden());
        mvc.perform(delete(API+"/1")).andExpect(status().isForbidden());
    }

    @Test
    void deniesAnonymousAccess() throws Exception {
        mvc.perform(get(API)).andExpect(status().isUnauthorized());
    }

    @Test
    void concurrentRequestsCannotBookSameHallTwice() throws Exception {
        var barrier = new CyclicBarrier(2);
        var pool = Executors.newFixedThreadPool(2);
        var body = new ScreeningRequest(film, hall, LocalDateTime.parse(START), ScreeningTechnology.REGULAR, BigDecimal.TEN);
        Callable<Boolean> create = () -> {
            barrier.await(5, TimeUnit.SECONDS);
            try {
                service.create(body);
                return true;
            } catch (ScreeningOverlapException conflict) {
                return false;
            }
        };
        try {
            var first = pool.submit(create);
            var second = pool.submit(create);
            assertThat(first.get(10, TimeUnit.SECONDS)).isNotEqualTo(second.get(10, TimeUnit.SECONDS));
            assertThat(repository.count()).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }
}
