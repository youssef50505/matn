package io.github.youssef50505.matn.normalize;

import io.github.youssef50505.matn.chars.ArabicChars;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Turns one spelling of an Arabic text into a canonical one.
 *
 * <p>The same word is written many ways: with or without harakat, with an alef that carries a
 * hamza or without it, with a ta marbuta or a ha, with Arabic-Indic or Western digits. This
 * class applies the chosen rules in a single pass and keeps an offset map so callers can get
 * back to the original text.</p>
 */
@Component
public class ArabicNormalizer {

    private static final char REMOVED = '\u0000';

    /** Full normalization with the indexing rules. */
    public String normalize(String input) {
        return normalizeText(input, NormalizationOptions.SEARCH).text();
    }

    public NormalizedText normalizeText(String input, NormalizationOptions options) {
        Objects.requireNonNull(options, "options");
        if (input == null || input.isEmpty()) {
            return NormalizedText.empty();
        }

        StringBuilder out = new StringBuilder(input.length());
        int[] map = new int[input.length()];
        int size = 0;
        int pendingSpace = -1;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (ArabicChars.isInvisible(c)) {
                continue;
            }
            if (options.removeDiacritics() && ArabicChars.isDiacritic(c)) {
                continue;
            }
            if (options.removeTatweel() && c == ArabicChars.TATWEEL) {
                continue;
            }
            if (ArabicChars.isSpace(c)) {
                if (!options.collapseWhitespace()) {
                    out.append(' ');
                    map[size++] = i;
                    continue;
                }
                if (size > 0 && pendingSpace < 0) {
                    pendingSpace = i;
                }
                continue;
            }

            char mapped = mapCharacter(c, options);
            if (mapped == REMOVED) {
                continue;
            }
            if (pendingSpace >= 0) {
                out.append(' ');
                map[size++] = pendingSpace;
                pendingSpace = -1;
            }
            out.append(mapped);
            map[size++] = i;
        }

        if (size == 0) {
            return NormalizedText.empty();
        }
        int[] trimmed = new int[size];
        System.arraycopy(map, 0, trimmed, 0, size);
        return new NormalizedText(out.toString(), trimmed);
    }

    private static char mapCharacter(char c, NormalizationOptions options) {
        char result = c;

        if (options.unifyAlef() && ArabicChars.isAlefVariant(result)) {
            result = ArabicChars.ALEF;
        }
        if (options.unifyHamzaSeats()) {
            if (result == ArabicChars.WAW_WITH_HAMZA) {
                result = 'و';
            } else if (result == ArabicChars.YEH_WITH_HAMZA) {
                result = ArabicChars.YEH;
            }
        }
        if (options.taMarbutaToHa() && result == ArabicChars.TEH_MARBUTA) {
            result = ArabicChars.HEH;
        }
        if (options.alefMaqsuraToYa() && result == ArabicChars.ALEF_MAKSURA) {
            result = ArabicChars.YEH;
        }
        if (options.arabicDigitsToAscii() && ArabicChars.isArabicDigit(result)) {
            result = (char) ('0' + (result <= '\u0669' ? result - '\u0660' : result - '\u06F0'));
        }
        if (options.lowercaseLatin() && result >= 'A' && result <= 'Z') {
            result = Character.toLowerCase(result);
        }
        if (options.removePunctuation() && !Character.isLetterOrDigit(result)) {
            return REMOVED;
        }
        return result;
    }
}
