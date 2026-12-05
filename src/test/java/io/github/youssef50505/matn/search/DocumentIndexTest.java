package io.github.youssef50505.matn.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.youssef50505.matn.config.MatnProperties;
import io.github.youssef50505.matn.error.IndexFullException;
import io.github.youssef50505.matn.error.InvalidQueryException;
import io.github.youssef50505.matn.normalize.ArabicNormalizer;
import io.github.youssef50505.matn.tokenize.ArabicTokenizer;
import java.util.List;
import org.junit.jupiter.api.Test;

class DocumentIndexTest {

    private final ArabicNormalizer normalizer = new ArabicNormalizer();
    private final ArabicTokenizer tokenizer = new ArabicTokenizer();

    private DocumentIndex index(int maxDocuments) {
        return new DocumentIndex(normalizer, tokenizer, new MatnProperties(new MatnProperties.Index(maxDocuments)));
    }

    @Test
    void storesReadsAndDeletesDocuments() {
        DocumentIndex index = index(10);
        Document stored = index.put("doc-1", "عنوان", "نص");

        assertThat(stored.id()).isEqualTo("doc-1");
        assertThat(index.get("doc-1")).isPresent();
        assertThat(index.size()).isEqualTo(1);
        assertThat(index.delete("doc-1")).isTrue();
        assertThat(index.delete("doc-1")).isFalse();
        assertThat(index.get("doc-1")).isEmpty();
    }

    @Test
    void matchesDespiteDiacritics() {
        DocumentIndex index = index(10);
        index.put("doc-1", "الكتاب", "الكِتَابُ المدرسي");

        assertThat(index.search("كتاب", 10).hits()).hasSize(1);
        assertThat(index.search("الكتاب", 10).hits()).hasSize(1);
    }

    @Test
    void matchesDespiteAlefAndTaMarbutaSpelling() {
        DocumentIndex index = index(10);
        index.put("doc-1", "مدرسة", "أحمد في المدرسة");

        assertThat(index.search("احمد", 10).hits()).hasSize(1);
        assertThat(index.search("مدرسه", 10).hits()).hasSize(1);
    }

    @Test
    void matchesWithoutTheDefiniteArticle() {
        DocumentIndex index = index(10);
        index.put("doc-1", "ضريبة الدخل", "تُحسب ضريبة الدخل سنوياً");

        assertThat(index.search("الضريبة", 10).hits()).hasSize(1);
        assertThat(index.search("ضريبة", 10).hits()).hasSize(1);
    }

    @Test
    void matchesWithoutSingleLetterPrefixes() {
        DocumentIndex index = index(10);
        index.put("doc-1", "ضريبة الدخل", "تُحسب ضريبة الدخل سنوياً");

        for (String prefix : List.of("و", "ب", "ك", "ل")) {
            assertThat(index.search(prefix + "ضريبة", 10).hits())
                    .as("prefix %s without definite article", prefix)
                    .hasSize(1);
            assertThat(index.search(prefix + "الضريبة", 10).hits())
                    .as("prefix %s with definite article", prefix)
                    .hasSize(1);
        }
    }

    @Test
    void onlyRemovesSingleLetterPrefixWhenThreeLettersRemain() {
        assertThat(DocumentIndex.variants("بنت")).containsExactly("بنت");
        assertThat(DocumentIndex.variants("بكتب")).containsExactly("بكتب", "كتب");
    }

    @Test
    void requiresEveryTerm() {
        DocumentIndex index = index(10);
        index.put("doc-1", "رياضة", "الرياضة مفيدة للصحة");

        assertThat(index.search("الرياضة الضرائب", 10).totalMatched()).isZero();
    }

    @Test
    void ranksTitleMatchesFirst() {
        DocumentIndex index = index(10);
        index.put("a-body", "ملاحظات", "الضرائب موضوع مهم");
        index.put("b-title", "الضرائب", "موضوع مهم");

        SearchResult result = index.search("الضرائب", 10);

        assertThat(result.hits()).extracting(SearchHit::id).containsExactly("b-title", "a-body");
        assertThat(result.hits().get(0).score()).isEqualTo(3.0);
        assertThat(result.hits().get(1).score()).isEqualTo(1.0);
    }

    @Test
    void givesAPhraseMatchMoreWeight() {
        DocumentIndex index = index(10);
        index.put("a-apart", "ملاحظات", "ضريبة على الدخل");
        index.put("b-phrase", "ملاحظات", "ضريبة الدخل في مصر");

        SearchResult result = index.search("ضريبة الدخل", 10);

        assertThat(result.hits()).extracting(SearchHit::id).containsExactly("b-phrase", "a-apart");
        assertThat(result.hits().get(0).score()).isEqualTo(4.0);
    }

    @Test
    void breaksTiesByDocumentId() {
        DocumentIndex index = index(10);
        index.put("z-doc", "ملاحظات", "نص عن الضرائب");
        index.put("a-doc", "ملاحظات", "نص عن الضرائب");

        assertThat(index.search("الضرائب", 10).hits()).extracting(SearchHit::id).containsExactly("a-doc", "z-doc");
    }

    @Test
    void snippetPointsAtTheOriginalCharacters() {
        DocumentIndex index = index(10);
        index.put("doc-1", "محاسبة", "المُحَاسَبَة المالية أداة أساسية");

        Snippet snippet = index.search("محاسبة", 10).hits().get(0).snippet();

        assertThat(snippet.highlights()).isNotEmpty();
        Highlight first = snippet.highlights().get(0);
        assertThat(snippet.text().substring(first.start(), first.end())).isEqualTo("مُحَاسَبَة");
    }

    @Test
    void snippetIsCutAroundTheMatchInLongTexts() {
        DocumentIndex index = index(10);
        String filler = "كلمة ".repeat(80);
        index.put("doc-1", "طويل", filler + "المحاسبة هنا " + filler);

        Snippet snippet = index.search("المحاسبة", 10).hits().get(0).snippet();

        assertThat(snippet.text()).contains("المحاسبة");
        assertThat(snippet.truncatedStart()).isTrue();
        assertThat(snippet.truncatedEnd()).isTrue();
        assertThat(snippet.text().length()).isLessThan(filler.length());
    }

    @Test
    void limitsThePageButReportsTheWholeMatchCount() {
        DocumentIndex index = index(10);
        index.put("a", "الضرائب", "نص");
        index.put("b", "الضرائب", "نص");
        index.put("c", "الضرائب", "نص");

        SearchResult result = index.search("الضرائب", 2);

        assertThat(result.totalMatched()).isEqualTo(3);
        assertThat(result.returned()).isEqualTo(2);
    }

    @Test
    void rejectsAQueryWithoutWords() {
        DocumentIndex index = index(10);
        index.put("doc-1", "عنوان", "نص");

        assertThatThrownBy(() -> index.search("، ؟ !", 10)).isInstanceOf(InvalidQueryException.class);
    }

    @Test
    void refusesToGrowPastTheLimit() {
        DocumentIndex index = index(2);
        index.put("a", "عنوان", "نص");
        index.put("b", "عنوان", "نص");

        assertThatThrownBy(() -> index.put("c", "عنوان", "نص"))
                .isInstanceOf(IndexFullException.class)
                .hasMessageContaining("2");
    }

    @Test
    void replacingADocumentReindexesTheNewText() {
        DocumentIndex index = index(10);
        index.put("doc-1", "قديم", "الضرائب");
        index.put("doc-1", "جديد", "الرياضة");

        assertThat(index.size()).isEqualTo(1);
        assertThat(index.search("الضرائب", 10).totalMatched()).isZero();
        assertThat(index.search("الرياضة", 10).totalMatched()).isEqualTo(1);
    }
}
