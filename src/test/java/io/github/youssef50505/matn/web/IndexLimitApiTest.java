package io.github.youssef50505.matn.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

/**
 * Runs against a context with room for a single document, which is the only way to reach the
 * full-index branch through HTTP.
 */
@SpringBootTest(properties = "matn.index.max-documents=1")
@AutoConfigureMockMvc
class IndexLimitApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DocumentIndex index;

    @BeforeEach
    void emptyTheIndex() {
        for (Document document : index.list(0, 100)) {
            index.delete(document.id());
        }
    }

    @Test
    void refusesANewDocumentOnceTheIndexIsFull() throws Exception {
        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"doc-1","title":"عنوان","text":"نص"}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"doc-2","title":"عنوان","text":"نص"}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Index is full"))
                .andExpect(jsonPath("$.maxDocuments").value(1));
    }

    @Test
    void stillAllowsReplacingTheDocumentItAlreadyHas() throws Exception {
        mockMvc.perform(post("/api/v1/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":"doc-1","title":"عنوان","text":"نص"}"""))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/v1/documents/doc-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"عنوان جديد","text":"نص جديد"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("عنوان جديد"));
    }
}
