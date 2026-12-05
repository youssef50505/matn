package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.error.InvalidQueryException;
import io.github.youssef50505.matn.search.DocumentIndex;
import io.github.youssef50505.matn.search.SearchResult;
import io.github.youssef50505.matn.config.ApiLimits;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
@Tag(name = "Search", description = "Search the in-memory index with Arabic-aware matching")
public class SearchController {

    private final DocumentIndex index;

    public SearchController(DocumentIndex index) {
        this.index = index;
    }

    @Operation(summary = "Search", description = "All query terms must be present. Title matches rank above body matches.")
    @PostMapping
    public SearchResult search(@Valid @RequestBody SearchRequest request) {
        return index.search(request.query(), request.limitOrDefault());
    }

    @Operation(summary = "Search with a query string", description = "Convenience form for browsers and curl.")
    @GetMapping
    public SearchResult search(
            @RequestParam("q") String q,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        if (q == null || q.isBlank()) {
            throw new InvalidQueryException("a query needs at least one letter or digit");
        }
        if (q.length() > ApiLimits.MAX_QUERY_LENGTH) {
            throw new InvalidQueryException("query must be at most 1000 characters");
        }
        return index.search(q, Math.min(Math.max(1, limit), ApiLimits.MAX_SEARCH_LIMIT));
    }
}
