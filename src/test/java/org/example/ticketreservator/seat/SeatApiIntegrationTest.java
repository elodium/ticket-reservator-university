package org.example.ticketreservator.seat;

import org.example.ticketreservator.hall.*;
import org.example.ticketreservator.reservation.ReservationStatus;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite::memory:",
        "spring.datasource.hikari.maximum-pool-size=1"
})
@AutoConfigureMockMvc
class SeatApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired HallRepository halls;
    @Autowired HallService hallService;
    @Autowired SeatRepository seats;
    @Autowired JdbcTemplate jdbc;
    long hallId;
    String collection;

    @BeforeEach
    void prepareHall() {
        halls.deleteAll();
        hallId = hallService.create(new HallRequest("Main")).id();
        collection = "/api/halls/" + hallId + "/seats";
    }

    private MockHttpServletRequestBuilder body(MockHttpServletRequestBuilder request, int row, int number, String type) {
        return request.contentType(APPLICATION_JSON).content("""
                {"row":%d,"number":%d,"type":"%s"}
                """.formatted(row, number, type));
    }

    private String add(String url, int row, int number) throws Exception {
        return mvc.perform(body(post(url), row, number, "STANDARD")).andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void managesSeatsAndListsOnlyThisHallInRowAndNumberOrder() throws Exception {
        mvc.perform(get(collection)).andExpect(content().json("[]"));
        String location = add(collection, 3, 10);
        add(collection, 1, 2);
        add(collection, 1, 1);
        long otherId = hallService.create(new HallRequest("Studio")).id();
        add("/api/halls/" + otherId + "/seats", 1, 1);
        mvc.perform(body(put(location), 2, 1, "COUPLE")).andExpect(status().isOk())
                .andExpect(jsonPath("$.hallId").value(hallId)).andExpect(jsonPath("$.type").value("COUPLE"));
        mvc.perform(get(collection)).andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].number").value(1)).andExpect(jsonPath("$[1].number").value(2))
                .andExpect(jsonPath("$[2].row").value(2));
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(delete(location)).andExpect(status().isNotFound());
        hallService.delete(hallId);
        assertThat(seats.count()).isEqualTo(1);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rejectsDuplicatePositionOnCreateAndUpdate() throws Exception {
        add(collection, 1, 1);
        String second = add(collection, 1, 2);
        mvc.perform(body(post(collection), 1, 1, "COUPLE")).andExpect(status().isConflict());
        mvc.perform(body(put(second), 1, 1, "STANDARD")).andExpect(status().isConflict());
        mvc.perform(get(collection)).andExpect(jsonPath("$[1].number").value(2));
    }

    @ParameterizedTest
    @EnumSource(ReservationStatus.class)
    @Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, statements = {
            "delete from reservation_seats where reservation_id = -1",
            "delete from reservations where id = -1",
            "delete from screenings where id = -1",
            "delete from films where id = -1",
            "delete from users where id = -1"
    })
    @WithMockUser(roles = "ADMIN")
    void preservesSeatsLinkedToAnyReservation(ReservationStatus reservationStatus) throws Exception {
        jdbc.update("insert into users(id, email, password, role) values (-1, 'seat@test.invalid', 'unused', 'CLIENT')");
        jdbc.update("insert into films(id, title, description, duration_minutes, genre) values (-1, 'Film', '', 60, 'Drama')");
        jdbc.update("""
                insert into screenings(id, hall_id, film_id, start_time, end_time, technology, base_price)
                values (-1, ?, -1, '2099-01-01T10:00:00', '2099-01-01T11:00:00', 'REGULAR', 10)
                """, hallId);
        jdbc.update("""
                insert into reservations(id, user_id, screening_id, status, total_price, created_at, payment_deadline)
                values (-1, -1, -1, ?, 10, '2099-01-01T09:00:00', '2099-01-01T09:15:00')
                """, reservationStatus.name());
        jdbc.update("insert into seats(id, hall_id, row_number, seat_number, type) values (-1, ?, 1, 1, 'STANDARD')", hallId);
        boolean active = reservationStatus == ReservationStatus.PENDING || reservationStatus == ReservationStatus.CONFIRMED;
        jdbc.update("""
                insert into reservation_seats(reservation_id, seat_id, screening_id, price, active)
                values (-1, -1, -1, 10, ?)
                """, active);

        mvc.perform(delete("/api/seats/-1")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Seat -1 has reservations and cannot be deleted"));
        assertThat(seats.existsById(-1L)).isTrue();
        assertThat(jdbc.queryForObject("select count(*) from reservation_seats where seat_id = -1", Integer.class))
                .isEqualTo(1);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void validatesInputAndChecksResourceExistence() throws Exception {
        mvc.perform(body(post(collection), 0, 1, "STANDARD")).andExpect(status().isBadRequest());
        mvc.perform(body(post(collection), 1, -1, "STANDARD")).andExpect(status().isBadRequest());
        mvc.perform(body(post(collection), 1, 1, "OTHER")).andExpect(status().isBadRequest());
        mvc.perform(post(collection).contentType(APPLICATION_JSON).content("{\"row\":1,\"number\":1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/halls/0/seats")).andExpect(status().isNotFound());
        mvc.perform(body(post("/api/halls/0/seats"), 1, 1, "STANDARD")).andExpect(status().isNotFound());
        mvc.perform(body(put("/api/seats/0"), 1, 1, "STANDARD")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientCanOnlyReadSeats() throws Exception {
        mvc.perform(get(collection)).andExpect(status().isOk());
        mvc.perform(body(post(collection), 1, 1, "STANDARD")).andExpect(status().isForbidden());
        mvc.perform(body(put("/api/seats/1"), 1, 1, "STANDARD")).andExpect(status().isForbidden());
        mvc.perform(delete("/api/seats/1")).andExpect(status().isForbidden());
    }

    @Test
    void deniesAnonymousAccess() throws Exception {
        mvc.perform(get(collection)).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/seats/1")).andExpect(status().isUnauthorized());
    }
}
