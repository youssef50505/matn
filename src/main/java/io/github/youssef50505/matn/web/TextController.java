package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.normalize.ArabicNormalizer;
import io.github.youssef50505.matn.normalize.NormalizationOptions;
import io.github.youssef50505.matn.normalize.NormalizedText;
import io.github.youssef50505.matn.tokenize.ArabicTokenizer;
import io.github.youssef50505.matn.tokenize.Token;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Text", description = "Normalization and tokenization of Arabic text")
public class TextController {

    private final ArabicNormalizer normalizer;
    private final ArabicTokenizer tokenizer;

    public TextController(ArabicNormalizer normalizer, ArabicTokenizer tokenizer) {
        this.normalizer = normalizer;
        this.tokenizer = tokenizer;
    }

    @Operation(
            summary = "Normalize a text",
            description = "Applies the requested rules and returns the canonical form. "
                    + "Omitted options fall back to the defaults: diacritics, tatweel and invisible "
                    + "controls removed, alef and hamza seats unified, ta marbuta kept, digits converted.")
    @PostMapping("/normalize")
    public NormalizeResponse normalize(@Valid @RequestBody NormalizeRequest request) {
        NormalizationOptions options = request.options() == null
                ? NormalizationOptions.DEFAULT
                : request.options().toOptions();
        NormalizedText normalized = normalizer.normalizeText(request.text(), options);
        String output = normalized.text();
        return new NormalizeResponse(
                request.text(), output, request.text().length(), output.length(), !request.text().equals(output), options);
    }

    @Operation(
            summary = "Split a text into tokens",
            description = "Returns each word with its start and end offset in the text that was sent, "
                    + "so a client can map a token back to the exact slice it came from.")
    @PostMapping("/tokenize")
    public TokenizeResponse tokenize(@Valid @RequestBody TokenizeRequest request) {
        List<Token> tokens = tokenizer.tokenize(request.text());
        return new TokenizeResponse(tokens, tokens.size());
    }
}
