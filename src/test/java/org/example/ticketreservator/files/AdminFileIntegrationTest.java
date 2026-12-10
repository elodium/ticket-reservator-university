package org.example.ticketreservator.files;

import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDateTime;
import org.example.ticketreservator.film.*;
import org.example.ticketreservator.hall.*;
import org.example.ticketreservator.seat.*;
import org.example.ticketreservator.screening.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.*;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class AdminFileIntegrationTest {
    @TempDir static Path directory;
    @DynamicPropertySource
    static void db(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + directory.resolve("files.db"));
    }
    static final String HALLS = "/api/admin/export/halls";
    static final String SHOWS = "/api/admin/export/screenings";
    static final String IMPORT = "/api/admin/import/halls";
    @Autowired MockMvc mvc;
    @Autowired HallRepository halls;
    @Autowired SeatRepository seats;
    @Autowired HallService hallService;
    @Autowired FilmService films;
    @Autowired ScreeningService screeningService;
    @Autowired ScreeningRepository screenings;

    @BeforeEach
    void clearData() {
        screenings.deleteAll();
        halls.deleteAll();
    }

    ResultActions upload(String name, byte[] bytes) throws Exception {
        return mvc.perform(multipart(IMPORT).file(new MockMultipartFile("file", name, "application/octet-stream", bytes)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"json", "xml"})
    void roundTrip(String format) throws Exception {
        byte[] empty = download(format);
        upload("empty." + format, empty).andExpect(status().isCreated()).andExpect(jsonPath("$.hallsCreated").value(0));
        byte[] fixture = Files.readAllBytes(Path.of("docs/examples/halls." + format));
        upload("example." + format, fixture).andExpect(status().isCreated())
                .andExpect(jsonPath("$.hallsCreated").value(1)).andExpect(jsonPath("$.seatsCreated").value(2));
        hallService.create(new HallRequest("Empty & quiet"));
        byte[] contents = download(format);
        halls.deleteAll();
        upload("download." + format, contents).andExpect(status().isCreated())
                .andExpect(jsonPath("$.hallsCreated").value(2)).andExpect(jsonPath("$.seatsCreated").value(2));
        assertThat(download(format)).isEqualTo(contents);
        upload("repeat." + format, contents).andExpect(status().isConflict());
    }

    byte[] download(String format) throws Exception {
        return mvc.perform(get(HALLS).param("format", format)).andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/" + format))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"halls." + format + "\""))
                .andReturn().getResponse().getContentAsByteArray();
    }

    @ParameterizedTest
    @ValueSource(strings = {"json", "xml"})
    void timetable(String format) throws Exception {
        long film = films.create(new FilmRequest("Solaris", "film", 100, "Drama")).id();
        long hall = hallService.create(new HallRequest("Studio")).id();
        screeningService.create(new ScreeningRequest(film,hall,LocalDateTime.parse("2026-12-07T23:00:00"),
                ScreeningTechnology.IMAX,new BigDecimal("21.50")));
        mvc.perform(get(SHOWS).param("format", format).param("date","2026-12-08")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Solaris"))));
        mvc.perform(get(SHOWS).param("format", format).param("date","2026-12-07").param("filmId","0"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Solaris"))));
        for (String query : new String[]{"", "?date=2026-12-07", "?filmId="+film, "?date=2026-12-07&filmId="+film}) {
            String result = mvc.perform(get(SHOWS+query).param("format",format)).andExpect(status().isOk())
                    .andExpect(header().exists("Content-Disposition")).andReturn().getResponse().getContentAsString(UTF_8);
            assertThat(result).contains("Solaris","Studio","2026-12-08T00:40","21.5","IMAX");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"halls\":[{\"name\":\"A\",\"seats\":[]},{\"name\":\"A\",\"seats\":[]}]}",
        "{\"halls\":[{\"name\":\"A\",\"seats\":[]},{\"name\":\"B\",\"seats\":[{\"row\":1,\"number\":1,\"type\":\"STANDARD\"},{\"row\":1,\"number\":1,\"type\":\"COUPLE\"}]}]}"})
    void rollsBackConflicts(String data) throws Exception {
        upload("bad.json",data.getBytes(UTF_8)).andExpect(status().isConflict());
        assertThat(halls.count()).isZero();
        assertThat(seats.count()).isZero();
    }

    @Test
    void existingHallAtEndOfXmlRollsBackFirstHall() throws Exception {
        hallService.create(new HallRequest("Existing"));
        String xml = "<halls><hall><name>New</name><seats/></hall><hall><name>Existing</name><seats/></hall></halls>";
        upload("conflict.xml", xml.getBytes(UTF_8)).andExpect(status().isConflict());
        assertThat(halls.findAll()).extracting(Hall::getName).containsExactly("Existing");
    }

    @Test
    void validationRollsBackAndIdentifiesRecord() throws Exception {
        String data = "{\"halls\":[{\"name\":\"A\",\"seats\":[]},{\"name\":\"B\",\"seats\":[{\"row\":0,\"number\":1,\"type\":\"COUPLE\"}]}]}";
        upload("bad.json",data.getBytes(UTF_8)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("halls[1].seats[0].row")));
        assertThat(halls.count()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"<wrong/>","<halls><hall><name>A</name></hall></halls>","<halls", "<!DOCTYPE halls><halls/>"})
    void rejectsInvalidXml(String xml) throws Exception {
        upload("bad.xml",xml.getBytes(UTF_8)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{}", "{", "null", "{\"halls\":[null]}", "{\"halls\":[]}{}", "{\"halls\":[],\"other\":1}",
        "{\"halls\":[{\"name\":\"A\",\"seats\":[{\"row\":1,\"number\":1,\"type\":\"OTHER\"}]}]}"})
    void rejectsInvalidJson(String json) throws Exception {
        upload("bad.json",json.getBytes(UTF_8)).andExpect(status().isBadRequest());
    }

    @Test
    void checksUploadAndExportParameters() throws Exception {
        upload("bad.txt", "{}".getBytes(UTF_8)).andExpect(status().isUnsupportedMediaType());
        mvc.perform(multipart(IMPORT)).andExpect(status().isBadRequest());
        mvc.perform(get(HALLS)).andExpect(status().isBadRequest());
        mvc.perform(get(SHOWS).param("format","csv")).andExpect(status().isBadRequest());
    }

    void checkAccess(int statusCode) throws Exception {
        mvc.perform(get(HALLS).param("format","json")).andExpect(status().is(statusCode));
        mvc.perform(get(SHOWS).param("format","xml")).andExpect(status().is(statusCode));
        upload("halls.json", "{}".getBytes(UTF_8)).andExpect(status().is(statusCode));
    }

    @Test @WithMockUser(roles="CLIENT")
    void forbidsClients() throws Exception { checkAccess(403); }

    @Test @org.springframework.security.test.context.support.WithAnonymousUser
    void requiresLogin() throws Exception { checkAccess(401); }
}
