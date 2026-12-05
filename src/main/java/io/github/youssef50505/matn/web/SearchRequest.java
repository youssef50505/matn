package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.config.ApiLimits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SearchRequest(
        @NotBlank(message = "query is required")
        @Size(max = ApiLimits.MAX_QUERY_LENGTH, message = "query must be at most 1000 characters")
        String query,
        @Min(value = 1, message = "limit must be at least 1")
        @Max(value = ApiLimits.MAX_SEARCH_LIMIT, message = "limit must be at most 50")
        Integer limit) {

    public int limitOrDefault() {
        return limit == null ? ApiLimits.DEFAULT_SEARCH_LIMIT : limit;
    }
}
