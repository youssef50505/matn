package io.github.youssef50505.matn.normalize;

/**
 * The switches of one normalization pass. Every switch is independent, so a caller can
 * keep diacritics for display and drop them for indexing in the same request.
 */
public record NormalizationOptions(
        boolean removeDiacritics,
        boolean removeTatweel,
        boolean unifyAlef,
        boolean unifyHamzaSeats,
        boolean taMarbutaToHa,
        boolean alefMaqsuraToYa,
        boolean arabicDigitsToAscii,
        boolean collapseWhitespace,
        boolean removePunctuation,
        boolean lowercaseLatin) {

    /** What a request gets when it sends no options. */
    public static final NormalizationOptions DEFAULT = new NormalizationOptions(
            true, true, true, false, false, true, true, true, false, true);

    /** The aggressive pass used for indexing and query terms. */
    public static final NormalizationOptions SEARCH = new NormalizationOptions(
            true, true, true, true, true, true, true, true, true, true);

    /** A pass that changes nothing; useful as a baseline in tests and comparisons. */
    public static final NormalizationOptions NONE = new NormalizationOptions(
            false, false, false, false, false, false, false, false, false, false);
}
