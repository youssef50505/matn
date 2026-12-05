package io.github.youssef50505.matn.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.youssef50505.matn.search.Document;
import io.github.youssef50505.matn.search.DocumentIndex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DocumentIndex index;

    @BeforeEach
    void emptyTheIndex() {
        for (Document document : index.list(0, 10_000)) {
            index.delete(document.id());
        }
    }

    @Test
    void normalizesTextWithTheDefaultOptions() throws Exception {
        mockMvc.perform(post("/api/v1/normalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"مُحَمَّدٌ أَحْمَد ١٢٣"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.normalized").value("محمد احمد 123"))
                .andExpect(jsonPath("$.changed").value(true))
                .andExpect(jsonPath("$.options.removeDiacritics").value(true))
                .andExpect(jsonPath("$.options.taMarbutaToHa").value(false));
    }

    @Test
    void honoursTheRequestedOptions() throws Exception {
        mockMvc.perform(post("/api/v1/normalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"مدرسة","options":{"taMarbutaToHa":true}}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.normalized").value("مدرسه"));
    }

    @Test
    void keepsUnchangedTextFlaggedAsUnchanged() throws Exception {
        mockMvc.perform(post("/api/v1/normalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"نص عربي"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changed").value(false));
    }

    @Test
    void rejectsBlankTextWithAProblemDocument() throws Exception {
        mockMvc.perform(post("/api/v1/normalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"  "}"""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Invalid request"))
                .andExpect(jsonPath("$.titleAr").value("طلب غير صالح"))
                .andExpect(jsonPath("$.errors[0].field").value("text"));
    }

    @Test
    void rejectsABodyThatIsNotJson() throws Exception {
        mockMvc.perform(post("/api/v1/normalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Unreadable request"));
    }

    @Test
    void returnsTokensWithOffsets() throws Exception {
        mockMvc.perform(post("/api/v1/tokenize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text":"نص عربي"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.tokens[0].text").value("نص"))
                .andExpect(jsonPath("$.tokens[1].start").value(3));
    }

    @Test
    void createsAndReadsADocument() throws Exception {
        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"doc-1","title":"الضرائب","text":"ضريبة الدخل في مصر"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/documents/doc-1"))
                .andExpect(jsonPath("$.id").value("doc-1"));

        mockMvc.perform(get("/api/v1/documents/doc-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("الضرائب"));
    }

    @Test
    void generatesAnIdWhenNoneIsGiven() throws Exception {
        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"بدون معرّف","text":"نص"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    void refusesADuplicateId() throws Exception {
        String body = """
                {"id":"doc-1","title":"عنوان","text":"نص"}""";
        mockMvc.perform(post("/api/v1/documents").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/documents").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Document already exists"));
    }

    @Test
    void reportsAMissingDocument() throws Exception {
        mockMvc.perform(get("/api/v1/documents/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Document not found"))
                .andExpect(jsonPath("$.titleAr").value("المستند غير موجود"));
    }

    @Test
    void replacesAndDeletesADocument() throws Exception {
        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"doc-1","title":"قديم","text":"الضرائب"}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/v1/documents/doc-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"جديد","text":"الرياضة"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("جديد"));

        mockMvc.perform(delete("/api/v1/documents/doc-1")).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/documents/doc-1")).andExpect(status().isNotFound());
    }

    @Test
    void searchesAndHighlights() throws Exception {
        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"doc-1","title":"محاسبة","text":"المُحَاسَبَة المالية أداة أساسية"}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"query":"محاسبة"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMatched").value(1))
                .andExpect(jsonPath("$.hits[0].id").value("doc-1"))
                .andExpect(jsonPath("$.hits[0].snippet.highlights").isNotEmpty());
    }

    @Test
    void searchesThroughTheQueryString() throws Exception {
        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"doc-1","title":"الضرائب","text":"ضريبة الدخل"}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/search").param("q", "الضرائب"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hits[0].id").value("doc-1"));
    }

    @Test
    void rejectsAQueryWithoutWords() throws Exception {
        mockMvc.perform(get("/api/v1/search").param("q", "؟"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid query"));
    }

    @Test
    void listsDocumentsWithPaging() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/v1/documents")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"id\":\"doc-" + i + "\",\"title\":\"عنوان\",\"text\":\"نص\"}"))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/v1/documents").param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.items.length()").value(2));
    }

    @Test
    void reportsIndexStatistics() throws Exception {
        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"doc-1","title":"عنوان","text":"نص"}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/index"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documents").value(1))
                .andExpect(jsonPath("$.maxDocuments").value(10000));
    }

    @Test
    void publishesTheOpenApiDocument() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Matn API"))
                .andExpect(jsonPath("$.paths").isNotEmpty());
    }

    @Test
    void servesThePlayground() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());

        String html = new String(
                mockMvc.perform(get("/index.html"))
                        .andExpect(status().isOk())
                        .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                        .andReturn()
                        .getResponse()
                        .getContentAsByteArray(),
                java.nio.charset.StandardCharsets.UTF_8);
        assertThat(html).contains("متن").contains("app.js");
    }

    @Test
    void reportsHealth() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
