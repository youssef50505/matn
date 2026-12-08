package io.github.youssef50505.matn.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * What the API does with a request that is wrong in a small way: a misspelled field, a
 * parameter that is not a number, a required parameter that is missing.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RequestValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anUnknownTopLevelFieldIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/normalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"مدرسة\",\"taMarbutaToHa\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid request"))
                .andExpect(jsonPath("$.detail").value("unknown field 'taMarbutaToHa'"));
    }

    @Test
    void anUnknownOptionIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/normalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"مدرسة\",\"options\":{\"bogusRule\":true}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("unknown field 'bogusRule'"));
    }

    @Test
    void anUnknownDocumentFieldIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"unknown-field\",\"title\":\"t\",\"text\":\"x\",\"extra\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("unknown field 'extra'"));
    }

    @Test
    void aParameterThatIsNotANumberIsDescribedInPlainWords() throws Exception {
        mockMvc.perform(get("/api/v1/search").param("q", "ضريبة").param("limit", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid parameter"))
                .andExpect(jsonPath("$.detail").value("parameter 'limit' must be a number"))
                .andExpect(jsonPath("$.detail").value(not(containsString("java.lang"))));
    }

    @Test
    void aMissingRequiredParameterIsNamed() throws Exception {
        mockMvc.perform(get("/api/v1/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid parameter"))
                .andExpect(jsonPath("$.detail").value("parameter 'q' is required"));
    }

    @Test
    void aValidBodyStillPasses() throws Exception {
        mockMvc.perform(post("/api/v1/normalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"مدرسة\",\"options\":{\"taMarbutaToHa\":true}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.normalized").value("مدرسه"))
                .andExpect(jsonPath("$.options.taMarbutaToHa").value(true));
    }
}
