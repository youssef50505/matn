package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.search.DocumentIndex;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/index")
@Tag(name = "Index", description = "What this instance currently holds")
public class IndexController {

    private final DocumentIndex index;

    public IndexController(DocumentIndex index) {
        this.index = index;
    }

    @Operation(summary = "Index statistics")
    @GetMapping
    public IndexStatsResponse stats() {
        return new IndexStatsResponse(index.size(), index.maxDocuments(), index.totalCharacters());
    }
}
