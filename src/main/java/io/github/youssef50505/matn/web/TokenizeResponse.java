package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.tokenize.Token;
import java.util.List;

public record TokenizeResponse(List<Token> tokens, int count) {

    public TokenizeResponse {
        tokens = List.copyOf(tokens);
    }
}
