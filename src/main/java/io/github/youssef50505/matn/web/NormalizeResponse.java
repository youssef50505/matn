package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.normalize.NormalizationOptions;

public record NormalizeResponse(
        String input,
        String normalized,
        int inputLength,
        int outputLength,
        boolean changed,
        NormalizationOptions options) {
}
