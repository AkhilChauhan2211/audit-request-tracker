package com.example.audit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:test")
@AutoConfigureMockMvc
@Transactional
class AuditApiTest {
    @Autowired MockMvc mvc;
    @Autowired AuditRepository repository;

    ResultActions create(String url) throws Exception {
        return mvc.perform(post("/api/audits").contentType(MediaType.APPLICATION_JSON)
                .content("{\"url\":\"" + url + "\"}"));
    }
    ResultActions move(Long id, String status) throws Exception {
        return mvc.perform(patch("/api/audits/{id}/status", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"" + status + "\"}"));
    }
    Long seed() { return repository.save(new AuditRequest("https://seed.test", "ok")).getId(); }

    @Test void createsPendingAudit() throws Exception {
        create("HTTPS://Example.com/a").andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value("https://example.com/a"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
    @Test void rejectsInvalidAndBlankUrls() throws Exception {
        for (String bad : new String[] {"", "not a url", "ftp://example.com", "https://"})
            create(bad).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.url").exists());
    }
    @Test void rejectsDuplicate() throws Exception {
        create("https://example.com").andExpect(status().isCreated());
        create("https://EXAMPLE.com/").andExpect(status().isConflict());
    }
    @Test void unknownIdIs404() throws Exception {
        mvc.perform(get("/api/audits/999999")).andExpect(status().isNotFound());
    }
    @Test void followsAllowedTransitions() throws Exception {
        Long id = seed();
        move(id, "IN_PROGRESS").andExpect(status().isOk());
        move(id, "COMPLETED").andExpect(status().isOk());
    }
    @Test void rejectsInvalidTransition() throws Exception {
        move(seed(), "COMPLETED").andExpect(status().isConflict());
    }
    @Test void exportsOnlyFilteredRowsAsCsv() throws Exception {
        seed();
        mvc.perform(get("/api/audits/export?status=PENDING"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("https://seed.test")));
        mvc.perform(get("/api/audits/export?status=FAILED"))
                .andExpect(content().string("id,url,status,createdAt,updatedAt,resultSummary\r\n"));
    }
    @Test void emptyListReturnsZeroItems() throws Exception {
        mvc.perform(get("/api/audits")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.totalItems").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }
}
