package io.github.youssef50505.matn.search;

import io.github.youssef50505.matn.normalize.ArabicNormalizer;
import io.github.youssef50505.matn.normalize.NormalizationOptions;
import io.github.youssef50505.matn.normalize.NormalizedText;

/**
 * A stored document together with its normalized title and body. The original text is kept
 * as is, so snippets are always cut from what the caller sent.
 */
final class IndexedDocument {

    private final Document document;
    private final NormalizedText normalizedTitle;
    private final NormalizedText normalizedText;

    private IndexedDocument(Document document, NormalizedText normalizedTitle, NormalizedText normalizedText) {
        this.document = document;
        this.normalizedTitle = normalizedTitle;
        this.normalizedText = normalizedText;
    }

    static IndexedDocument of(Document document, ArabicNormalizer normalizer) {
        return new IndexedDocument(
                document,
                normalizer.normalizeText(document.title(), NormalizationOptions.SEARCH),
                normalizer.normalizeText(document.text(), NormalizationOptions.SEARCH));
    }

    Document document() {
        return document;
    }

    NormalizedText normalizedTitle() {
        return normalizedTitle;
    }

    NormalizedText normalizedText() {
        return normalizedText;
    }
}
