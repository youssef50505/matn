package io.github.youssef50505.matn.search;

import io.github.youssef50505.matn.config.MatnProperties;
import io.github.youssef50505.matn.error.DocumentNotFoundException;
import io.github.youssef50505.matn.error.IndexFullException;
import io.github.youssef50505.matn.error.InvalidQueryException;
import io.github.youssef50505.matn.normalize.ArabicNormalizer;
import io.github.youssef50505.matn.normalize.NormalizedText;
import io.github.youssef50505.matn.tokenize.ArabicTokenizer;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * An in-memory document index with Arabic-aware matching.
 *
 * <p>Ranking, in plain words: every query term that appears in the title adds 3, every term
 * that appears only in the body adds 1, and a document that contains the whole query as one
 * phrase gets 2 more. A document is returned only when all terms are present. Ties are broken
 * by document id, so the same query always produces the same order.</p>
 *
 * <p>Matching is substring matching over the normalized text, which is what lets a query for
 * "كتاب" find "الكتاب" without a stemmer.</p>
 */
@Component
public class DocumentIndex {

    private static final int CONTEXT_BEFORE = 60;
    private static final int CONTEXT_AFTER = 120;
    private static final int MAX_SNIPPET = 180;
    private static final String DEFINITE_ARTICLE = "ال";
    private static final String SINGLE_LETTER_PREFIXES = "وبكل";

    private final ArabicNormalizer normalizer;
    private final ArabicTokenizer tokenizer;
    private final int maxDocuments;
    private final Map<String, IndexedDocument> documents = new ConcurrentHashMap<>();

    public DocumentIndex(ArabicNormalizer normalizer, ArabicTokenizer tokenizer, MatnProperties properties) {
        this.normalizer = Objects.requireNonNull(normalizer, "normalizer");
        this.tokenizer = Objects.requireNonNull(tokenizer, "tokenizer");
        this.maxDocuments = properties.index().maxDocuments();
    }

    public Document put(String id, String title, String text) {
        if (!documents.containsKey(id) && documents.size() >= maxDocuments) {
            throw new IndexFullException(maxDocuments);
        }
        Document document = new Document(id, title, text, Instant.now());
        documents.put(id, IndexedDocument.of(document, normalizer));
        return document;
    }

    public Optional<Document> get(String id) {
        IndexedDocument indexed = documents.get(id);
        return indexed == null ? Optional.empty() : Optional.of(indexed.document());
    }

    public Document require(String id) {
        return get(id).orElseThrow(() -> new DocumentNotFoundException(id));
    }

    public boolean delete(String id) {
        return documents.remove(id) != null;
    }

    public int size() {
        return documents.size();
    }

    public int maxDocuments() {
        return maxDocuments;
    }

    public long totalCharacters() {
        return documents.values().stream().mapToLong(indexed -> indexed.document().text().length()).sum();
    }

    /** Newest first, then by id, so paging is stable. */
    public List<Document> list(int offset, int limit) {
        return documents.values().stream()
                .map(IndexedDocument::document)
                .sorted(Comparator.comparing(Document::addedAt).reversed().thenComparing(Document::id))
                .skip(offset)
                .limit(limit)
                .toList();
    }

    public SearchResult search(String query, int limit) {
        Objects.requireNonNull(query, "query");
        String phrase = normalizer.normalize(query);
        List<String> terms = tokenizer.tokenizeToWords(phrase).stream().distinct().toList();
        if (terms.isEmpty()) {
            throw new InvalidQueryException("a query needs at least one letter or digit");
        }

        List<SearchHit> hits = new ArrayList<>();
        for (IndexedDocument indexed : documents.values()) {
            String title = indexed.normalizedTitle().text();
            String body = indexed.normalizedText().text();
            double score = 0;
            boolean matchesAll = true;
            List<String> needles = new ArrayList<>();
            for (String term : terms) {
                List<String> variants = variants(term);
                boolean inTitle = variants.stream().anyMatch(title::contains);
                boolean inBody = variants.stream().anyMatch(body::contains);
                if (!inTitle && !inBody) {
                    matchesAll = false;
                    break;
                }
                score += inTitle ? 3.0 : 1.0;
                needles.addAll(variants);
            }
            if (!matchesAll) {
                continue;
            }
            if (terms.size() > 1 && body.contains(phrase)) {
                score += 2.0;
            }
            hits.add(new SearchHit(indexed.document().id(), indexed.document().title(), round(score), snippet(indexed, needles)));
        }

        hits.sort(Comparator.comparingDouble(SearchHit::score).reversed().thenComparing(SearchHit::id));
        int total = hits.size();
        List<SearchHit> page = List.copyOf(hits.subList(0, Math.min(limit, total)));
        return new SearchResult(query, total, page.size(), page);
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * A query word and the forms it should also match. Arabic attaches the definite article and
     * single-letter prepositions/conjunctions directly to the word, so a search for "بالضريبة"
     * has to find "ضريبة" and the other way round.
     */
    static List<String> variants(String term) {
        List<String> forms = new ArrayList<>(3);
        forms.add(term);

        String base = term;
        if (term.length() > 3 && SINGLE_LETTER_PREFIXES.indexOf(term.charAt(0)) >= 0) {
            base = term.substring(1);
            forms.add(base);
        }

        if (base.length() > 3 && base.startsWith(DEFINITE_ARTICLE)) {
            forms.add(base.substring(DEFINITE_ARTICLE.length()));
        }
        return List.copyOf(forms);
    }

    private Snippet snippet(IndexedDocument indexed, List<String> terms) {
        String original = indexed.document().text();
        NormalizedText normalized = indexed.normalizedText();

        int firstNormalized = -1;
        for (String term : terms) {
            int at = normalized.text().indexOf(term);
            if (at >= 0 && (firstNormalized < 0 || at < firstNormalized)) {
                firstNormalized = at;
            }
        }
        if (firstNormalized < 0) {
            int end = Math.min(original.length(), MAX_SNIPPET);
            return new Snippet(original.substring(0, end), List.of(), false, end < original.length());
        }

        int anchor = normalized.originalIndexAt(firstNormalized);
        int start = Math.max(0, anchor - CONTEXT_BEFORE);
        int end = Math.min(original.length(), anchor + CONTEXT_AFTER);
        if (start > 0) {
            int space = original.indexOf(' ', start);
            if (space >= 0 && space < anchor) {
                start = space + 1;
            }
        }
        if (end < original.length()) {
            int space = original.lastIndexOf(' ', end);
            if (space > anchor) {
                end = space;
            }
        }

        return new Snippet(original.substring(start, end), highlights(indexed, terms, start, end), start > 0, end < original.length());
    }

    private List<Highlight> highlights(IndexedDocument indexed, List<String> terms, int from, int to) {
        NormalizedText normalized = indexed.normalizedText();
        String text = normalized.text();
        List<Highlight> found = new ArrayList<>();
        for (String term : terms) {
            int at = text.indexOf(term);
            while (at >= 0) {
                int start = normalized.originalIndexAt(at);
                int end = normalized.originalEndAt(at + term.length());
                if (end > start && start >= from && end <= to) {
                    found.add(new Highlight(start - from, end - from));
                }
                at = text.indexOf(term, at + 1);
            }
        }
        found.sort(Comparator.comparingInt(Highlight::start).thenComparingInt(Highlight::end));

        List<Highlight> merged = new ArrayList<>();
        for (Highlight highlight : found) {
            if (!merged.isEmpty() && highlight.start() <= merged.get(merged.size() - 1).end()) {
                Highlight last = merged.remove(merged.size() - 1);
                merged.add(new Highlight(last.start(), Math.max(last.end(), highlight.end())));
            } else {
                merged.add(highlight);
            }
        }
        return merged;
    }
}
