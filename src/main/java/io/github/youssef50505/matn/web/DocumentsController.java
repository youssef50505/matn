package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.config.ApiLimits;
import io.github.youssef50505.matn.error.DocumentAlreadyExistsException;
import io.github.youssef50505.matn.error.DocumentNotFoundException;
import io.github.youssef50505.matn.search.Document;
import io.github.youssef50505.matn.search.DocumentIndex;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/documents")
@Tag(name = "Documents", description = "Add, read, replace and delete indexed documents")
public class DocumentsController {

    private final DocumentIndex index;

    public DocumentsController(DocumentIndex index) {
        this.index = index;
    }

    @Operation(summary = "Add a document", description = "The id is optional; when it is omitted the server generates one.")
    @PostMapping
    public ResponseEntity<DocumentResponse> create(@Valid @RequestBody CreateDocumentRequest request) {
        String id = (request.id() == null || request.id().isBlank()) ? UUID.randomUUID().toString() : request.id();
        if (index.get(id).isPresent()) {
            throw new DocumentAlreadyExistsException(id);
        }
        Document document = index.put(id, request.title(), request.text());
        return ResponseEntity.created(URI.create("/api/v1/documents/" + id)).body(DocumentResponse.from(document));
    }

    @Operation(summary = "Read one document")
    @GetMapping("/{id}")
    public DocumentResponse get(@PathVariable String id) {
        return DocumentResponse.from(index.require(id));
    }

    @Operation(summary = "Replace a document", description = "Keeps the id and re-indexes the new text.")
    @PutMapping("/{id}")
    public DocumentResponse replace(@PathVariable String id, @Valid @RequestBody ReplaceDocumentRequest request) {
        if (index.get(id).isEmpty()) {
            throw new DocumentNotFoundException(id);
        }
        return DocumentResponse.from(index.put(id, request.title(), request.text()));
    }

    @Operation(summary = "Delete a document")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (!index.delete(id)) {
            throw new DocumentNotFoundException(id);
        }
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "List documents", description = "Newest first. The total is the size of the whole index.")
    @GetMapping
    public DocumentPage list(
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "20") int limit) {
        int safeOffset = Math.max(0, offset);
        int safeLimit = Math.min(Math.max(1, limit), ApiLimits.MAX_PAGE_SIZE);
        List<DocumentSummary> items = index.list(safeOffset, safeLimit).stream().map(DocumentSummary::from).toList();
        return new DocumentPage(index.size(), safeOffset, safeLimit, items);
    }
}
