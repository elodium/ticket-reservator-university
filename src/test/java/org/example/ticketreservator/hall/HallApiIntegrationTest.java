package org.example.ticketreservator.hall;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite::memory:",
        "spring.datasource.hikari.maximum-pool-size=1"
})
@AutoConfigureMockMvc
class HallApiIntegrationTest {

    private static final String HALLS = "/api/halls";
    private static final String MAIN = "{\"name\":\"Main\"}";

    @Autowired
    MockMvc mvc;

    @Autowired
    HallRepository halls;

    @BeforeEach
    void clearHalls() {
        halls.deleteAll();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void managesHallThroughApi() throws Exception {
        String location = mvc.perform(post(HALLS).contentType(MediaType.APPLICATION_JSON).content(MAIN))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getHeader("Location");
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Studio\"}"))
                .andExpect(status().isOk());
        mvc.perform(get(location)).andExpect(jsonPath("$.name").value("Studio"));
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void rejectsBlankAndDuplicateNames() throws Exception {
        halls.save(new Hall("Main"));
        Hall studio = halls.save(new Hall("Studio"));
        mvc.perform(post(HALLS).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(HALLS).contentType(MediaType.APPLICATION_JSON).content(MAIN))
                .andExpect(status().isConflict());
        mvc.perform(put(HALLS + "/" + studio.getId()).contentType(MediaType.APPLICATION_JSON).content(MAIN))
                .andExpect(status().isConflict());
        mvc.perform(get(HALLS + "/" + studio.getId())).andExpect(jsonPath("$.name").value("Studio"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientCanOnlyReadHalls() throws Exception {
        halls.save(new Hall("Main"));
        mvc.perform(get(HALLS)).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Main"));
        mvc.perform(post(HALLS).contentType(MediaType.APPLICATION_JSON).content(MAIN))
                .andExpect(status().isForbidden());
        mvc.perform(put(HALLS + "/1").contentType(MediaType.APPLICATION_JSON).content(MAIN))
                .andExpect(status().isForbidden());
        mvc.perform(delete(HALLS + "/1")).andExpect(status().isForbidden());
    }

    @Test
    void anonymousUserCannotReadHalls() throws Exception {
        mvc.perform(get(HALLS)).andExpect(status().isUnauthorized());
    }
}
