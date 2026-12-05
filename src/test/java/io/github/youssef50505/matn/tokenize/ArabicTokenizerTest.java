package io.github.youssef50505.matn.tokenize;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class ArabicTokenizerTest {

    private final ArabicTokenizer tokenizer = new ArabicTokenizer();

    @Test
    void splitsOnSpacesAndArabicPunctuation() {
        List<String> words = tokenizer.tokenizeToWords("مرحبا، بالعالم! كيف حالك؟");
        assertThat(words).containsExactly("مرحبا", "بالعالم", "كيف", "حالك");
    }

    @Test
    void keepsOffsetsOfEveryToken() {
        List<Token> tokens = tokenizer.tokenize("نص عربي");

        assertThat(tokens).hasSize(2);
        assertThat(tokens.get(0)).isEqualTo(new Token("نص", 0, 2));
        assertThat(tokens.get(1)).isEqualTo(new Token("عربي", 3, 7));
    }

    @Test
    void keepsHarakatInsideTheToken() {
        List<Token> tokens = tokenizer.tokenize("مُحَمَّدٌ كتب");
        assertThat(tokens.get(0).text()).isEqualTo("مُحَمَّدٌ");
        assertThat(tokens.get(0).end()).isEqualTo(9);
    }

    @Test
    void treatsDigitsAndLatinAsWords() {
        assertThat(tokenizer.tokenizeToWords("Spring Boot 3")).containsExactly("Spring", "Boot", "3");
    }

    @Test
    void handlesEmptyInput() {
        assertThat(tokenizer.tokenize("")).isEmpty();
        assertThat(tokenizer.tokenize(null)).isEmpty();
        assertThat(tokenizer.tokenize("   ")).isEmpty();
    }

    @Test
    void keepsTatweelInsideTheToken() {
        assertThat(tokenizer.tokenizeToWords("محـــمد")).containsExactly("محـــمد");
    }
}
