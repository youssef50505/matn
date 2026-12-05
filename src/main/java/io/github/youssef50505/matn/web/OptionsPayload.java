package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.normalize.NormalizationOptions;

/**
 * The optional {@code options} object of a request. Every field is nullable so an omitted
 * field keeps the default instead of turning into {@code false}.
 */
public record OptionsPayload(
        Boolean removeDiacritics,
        Boolean removeTatweel,
        Boolean unifyAlef,
        Boolean unifyHamzaSeats,
        Boolean taMarbutaToHa,
        Boolean alefMaqsuraToYa,
        Boolean arabicDigitsToAscii,
        Boolean collapseWhitespace,
        Boolean removePunctuation,
        Boolean lowercaseLatin) {

    public NormalizationOptions toOptions() {
        NormalizationOptions defaults = NormalizationOptions.DEFAULT;
        return new NormalizationOptions(
                value(removeDiacritics, defaults.removeDiacritics()),
                value(removeTatweel, defaults.removeTatweel()),
                value(unifyAlef, defaults.unifyAlef()),
                value(unifyHamzaSeats, defaults.unifyHamzaSeats()),
                value(taMarbutaToHa, defaults.taMarbutaToHa()),
                value(alefMaqsuraToYa, defaults.alefMaqsuraToYa()),
                value(arabicDigitsToAscii, defaults.arabicDigitsToAscii()),
                value(collapseWhitespace, defaults.collapseWhitespace()),
                value(removePunctuation, defaults.removePunctuation()),
                value(lowercaseLatin, defaults.lowercaseLatin()));
    }

    private static boolean value(Boolean requested, boolean fallback) {
        return requested == null ? fallback : requested;
    }
}
