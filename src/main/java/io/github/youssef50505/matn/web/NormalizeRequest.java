package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.config.ApiLimits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NormalizeRequest(
        @NotBlank(message = "text is required")
        @Size(max = ApiLimits.MAX_TEXT_LENGTH, message = "text must be at most 200000 characters")
        String text,
        OptionsPayload options) {
}
