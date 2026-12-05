package io.github.youssef50505.matn.tokenize;

import io.github.youssef50505.matn.chars.ArabicChars;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Splits a text into words and keeps each word's offset.
 *
 * <p>Arabic punctuation such as the Arabic comma, semicolon and question mark is not a letter
 * and therefore ends a token, the same way a space does. Harakat stay inside the token so a
 * highlighted match never separates a letter from its shadda.</p>
 */
@Component
public class ArabicTokenizer {

    public List<Token> tokenize(String text) {
        if (text == null || text.isEmpty()) {
            return List.of();
        }
        List<Token> tokens = new ArrayList<>();
        int start = -1;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (ArabicChars.isTokenChar(c)) {
                if (start < 0) {
                    start = i;
                }
            } else if (start >= 0) {
                tokens.add(new Token(text.substring(start, i), start, i));
                start = -1;
            }
        }
        if (start >= 0) {
            tokens.add(new Token(text.substring(start), start, text.length()));
        }
        return tokens;
    }

    public List<String> tokenizeToWords(String text) {
        return tokenize(text).stream().map(Token::text).toList();
    }
}
