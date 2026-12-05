package io.github.youssef50505.matn.chars;

/**
 * Character classes and code points used across the Arabic text pipeline.
 *
 * <p>Every constant is written as an explicit code point so the source stays readable
 * regardless of the editor or terminal it is opened in.</p>
 */
public final class ArabicChars {

    public static final char HAMZA = '\u0621';
    public static final char ALEF_WITH_MADDA = '\u0622';
    public static final char ALEF_WITH_HAMZA_ABOVE = '\u0623';
    public static final char WAW_WITH_HAMZA = '\u0624';
    public static final char ALEF_WITH_HAMZA_BELOW = '\u0625';
    public static final char YEH_WITH_HAMZA = '\u0626';
    public static final char ALEF = '\u0627';
    public static final char TEH_MARBUTA = '\u0629';
    public static final char HEH = '\u0647';
    public static final char TATWEEL = '\u0640';
    public static final char ALEF_MAKSURA = '\u0649';
    public static final char YEH = '\u064A';
    public static final char ALEF_WASLA = '\u0671';

    private ArabicChars() {
    }

    /** Harakat, tanween, shadda, sukun, superscript alef and Quranic annotation marks. */
    public static boolean isDiacritic(char c) {
        return (c >= '\u064B' && c <= '\u065F') || c == '\u0670' || (c >= '\u06D6' && c <= '\u06ED');
    }

    /** Every letter that readers treat as an alef. */
    public static boolean isAlefVariant(char c) {
        return c == ALEF || c == ALEF_WITH_HAMZA_ABOVE || c == ALEF_WITH_HAMZA_BELOW
                || c == ALEF_WITH_MADDA || c == ALEF_WASLA;
    }

    /** Bidi controls, zero width joiners and the byte order mark: invisible, never content. */
    public static boolean isInvisible(char c) {
        return c == '\u200B' || c == '\u200C' || c == '\u200D' || c == '\u200E' || c == '\u200F'
                || (c >= '\u202A' && c <= '\u202E')
                || (c >= '\u2066' && c <= '\u2069')
                || c == '\uFEFF';
    }

    public static boolean isArabicLetter(char c) {
        return (c >= '\u0621' && c <= '\u064A') || (c >= '\u066E' && c <= '\u06D3') || (c >= '\u06FA' && c <= '\u06FF');
    }

    /** Arabic-Indic (U+0660..) and Eastern Arabic-Indic (U+06F0..) digits. */
    public static boolean isArabicDigit(char c) {
        return (c >= '\u0660' && c <= '\u0669') || (c >= '\u06F0' && c <= '\u06F9');
    }

    /** Characters that stay inside a token: letters, digits, harakat and tatweel. */
    public static boolean isTokenChar(char c) {
        return Character.isLetterOrDigit(c) || isDiacritic(c) || c == TATWEEL || isArabicLetter(c);
    }

    /** Non breaking space and the other space characters a copied text brings along. */
    public static boolean isSpace(char c) {
        return Character.isWhitespace(c) || c == '\u00A0' || c == '\u2007' || c == '\u202F';
    }
}
