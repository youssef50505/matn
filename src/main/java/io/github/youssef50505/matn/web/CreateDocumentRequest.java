package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.config.ApiLimits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of a create request. The id is optional: when it is left out the server generates one.
 */
public record CreateDocumentRequest(
        @Pattern(regexp = "[A-Za-z0-9_-]{1,64}", message = "id may only contain letters, digits, '-' and '_'")
        String id,
        @NotBlank(message = "title is required")
        @Size(max = ApiLimits.MAX_TITLE_LENGTH, message = "title must be at most 200 characters")
        String title,
        @NotBlank(message = "text is required")
        @Size(max = ApiLimits.MAX_TEXT_LENGTH, message = "text must be at most 200000 characters")
        String text) {
}
