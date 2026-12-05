package io.github.youssef50505.matn.normalize;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ArabicNormalizerTest {

    private final ArabicNormalizer normalizer = new ArabicNormalizer();

    @Test
    @DisplayName("harakat, shadda and tanween are dropped")
    void dropsHarakat() {
        assertThat(normalizer.normalize("مُحَمَّدٌ")).isEqualTo("محمد");
    }

    @Test
    void dropsSuperscriptAlef() {
        assertThat(normalizer.normalize("هٰذَا")).isEqualTo("هذا");
    }

    @Test
    void dropsTatweel() {
        assertThat(normalizer.normalize("محـــمد")).isEqualTo("محمد");
    }

    @Test
    void unifiesAlefVariants() {
        assertThat(normalizer.normalize("أحمد إبراهيم آدم ٱلله"))
                .isEqualTo("احمد ابراهيم ادم الله");
    }

    @Test
    void unifiesHamzaSeats() {
        assertThat(normalizer.normalize("مسؤول رئيس")).isEqualTo("مسوول رييس");
    }

    @Test
    void keepsHamzaSeatsByDefaultAndFoldsThemForSearch() {
        assertThat(normalizer.normalizeText("مسؤول رئيس", NormalizationOptions.DEFAULT).text())
                .isEqualTo("مسؤول رئيس");
        assertThat(normalizer.normalize("مسؤول رئيس")).isEqualTo("مسوول رييس");
    }

    @Test
    void alefMaqsuraBecomesYeh() {
        assertThat(normalizer.normalize("مصطفى")).isEqualTo("مصطفي");
    }

    @Test
    void taMarbutaIsKeptByDefaultAndFoldedForSearch() {
        assertThat(normalizer.normalizeText("مدرسة", NormalizationOptions.DEFAULT).text())
                .isEqualTo("مدرسة");
        assertThat(normalizer.normalize("مدرسة")).isEqualTo("مدرسه");
    }

    @ParameterizedTest
    @CsvSource({
            "'١٢٣', '123'",
            "'۱۲۳', '123'",
            "'الفصل ١٢ من ٢٠٢٦', 'الفصل 12 من 2026'"
    })
    void convertsArabicIndicDigits(String input, String expected) {
        assertThat(normalizer.normalize(input)).isEqualTo(expected);
    }

    @Test
    void collapsesWhitespaceAndTrims() {
        assertThat(normalizer.normalize("  نص \t عربي \n\n جديد ")).isEqualTo("نص عربي جديد");
    }

    @Test
    void keepsWhitespaceWhenCollapsingIsOff() {
        assertThat(normalizer.normalizeText("نص   عربي", NormalizationOptions.NONE).text())
                .isEqualTo("نص   عربي");
    }

    @Test
    void removesBidiControlsAndZeroWidthCharacters() {
        String input = "\uFEFFنص\u200F عربي\u200C";
        assertThat(normalizer.normalize(input)).isEqualTo("نص عربي");
    }

    @Test
    void keepsPunctuationByDefaultAndCanRemoveIt() {
        assertThat(normalizer.normalizeText("مرحبا، بالعالم!", NormalizationOptions.DEFAULT).text())
                .isEqualTo("مرحبا، بالعالم!");
        assertThat(normalizer.normalizeText("مرحبا، بالعالم!", NormalizationOptions.SEARCH).text())
                .isEqualTo("مرحبا بالعالم");
    }

    @Test
    void lowercasesLatinLetters() {
        assertThat(normalizer.normalize("Spring Boot")).isEqualTo("spring boot");
    }

    @Test
    @DisplayName("the offset map points back at the original characters")
    void mapsBackToOriginalIndexes() {
        // م(0) ُ(1) ح(2) َ(3) م(4) ّ(5) َ(6) د(7) ٌ(8)
        NormalizedText normalized = normalizer.normalizeText("مُحَمَّدٌ", NormalizationOptions.SEARCH);

        assertThat(normalized.text()).isEqualTo("محمد");
        assertThat(normalized.originalIndexAt(0)).isZero();
        assertThat(normalized.originalIndexAt(1)).isEqualTo(2);
        assertThat(normalized.originalIndexAt(2)).isEqualTo(4);
        assertThat(normalized.originalIndexAt(3)).isEqualTo(7);
        assertThat(normalized.originalEndAt(4)).isEqualTo(8);
    }

    @Test
    void offsetMapSkipsRemovedLeadingSpace() {
        NormalizedText normalized = normalizer.normalizeText("  نص", NormalizationOptions.SEARCH);
        assertThat(normalized.text()).isEqualTo("نص");
        assertThat(normalized.originalIndexAt(0)).isEqualTo(2);
    }

    @Test
    void emptyAndNullGiveEmptyText() {
        assertThat(normalizer.normalize("").isEmpty()).isTrue();
        assertThat(normalizer.normalize(null).isEmpty()).isTrue();
        assertThat(normalizer.normalize("   ").isEmpty()).isTrue();
    }

    @Test
    void normalizationIsIdempotent() {
        String once = normalizer.normalize("الأَسْئِلَةُ المُتَكَرِّرَة ١٢٣");
        assertThat(normalizer.normalize(once)).isEqualTo(once);
    }
}
