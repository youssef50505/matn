# متن · Matn

**Arabic text normalization and search API** — one Spring Boot service that maps every common spelling of an Arabic word to a canonical form, then indexes and searches it.

[![CI](https://github.com/youssef50505/matn/actions/workflows/ci.yml/badge.svg)](https://github.com/youssef50505/matn/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/youssef50505/matn)](https://github.com/youssef50505/matn/releases)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)](https://spring.io/projects/spring-boot)
[![Tests](https://img.shields.io/badge/tests-68-brightgreen)](https://github.com/youssef50505/matn/tree/main/src/test/java)
[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

![Matn playground, search tab](docs/screenshots/hero.png)

## Why this exists

Arabic text on the web is written inconsistently. The same word arrives with harakat or without them, with `أ` in one record and `ا` in the next, with `ة` in a title and `ه` in a search box, with `١٢٣` in one place and `123` in another. A plain `contains()` comparison fails on all of it, and a full search engine is a heavy dependency for a small service.

Matn does the small, well-defined part properly:

- it normalizes a text with ten independent rules and tells you exactly what changed,
- it keeps an offset map from the normalized text back to the original, so a search hit points at the user's own characters, harakat included,
- it indexes documents in memory and answers queries that ignore spelling differences,
- it documents every error as an RFC 9457 problem document, with an Arabic title next to the English one.

## Screenshots

The playground is served by the application itself at `/`, so the screenshots below come from the running service, not from a mockup.

| Normalize | Search |
| --- | --- |
| ![Normalize tab](docs/screenshots/playground-normalize.png) | ![Search tab](docs/screenshots/playground-search.png) |

Swagger UI is generated from the code at `/swagger-ui.html`:

![Swagger UI](docs/screenshots/swagger-ui.png)

## Quick start

**Docker** (image published on every release):

```bash
docker run --rm -p 8080:8080 ghcr.io/youssef50505/matn:latest
```

**Jar** (attached to every [release](https://github.com/youssef50505/matn/releases)):

```bash
java -jar matn-1.0.0.jar
```

**From source** (JDK 21 required, the Maven wrapper is included):

```bash
./mvnw spring-boot:run
```

Then:

- playground: <http://localhost:8080/>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI document: <http://localhost:8080/v3/api-docs>
- health: <http://localhost:8080/actuator/health>

## Endpoints

| Method | Path | What it does |
| --- | --- | --- |
| `POST` | `/api/v1/normalize` | Normalize a text with the rules you choose |
| `POST` | `/api/v1/tokenize` | Split a text into words with their offsets |
| `POST` | `/api/v1/documents` | Add a document to the index |
| `GET` | `/api/v1/documents` | List documents, newest first |
| `GET` | `/api/v1/documents/{id}` | Read one document |
| `PUT` | `/api/v1/documents/{id}` | Replace a document and re-index it |
| `DELETE` | `/api/v1/documents/{id}` | Delete a document |
| `POST` | `/api/v1/search` | Search the index |
| `GET` | `/api/v1/search?q=...` | Same, for browsers and curl. `q` must be URL-encoded (`curl -G --data-urlencode`) |
| `GET` | `/api/v1/index` | How many documents and characters this instance holds |

### Normalize

```bash
curl -s -X POST http://localhost:8080/api/v1/normalize \
  -H 'Content-Type: application/json' \
  -d '{"text":"الأَسْئِلَةُ المُتَكَرِّرَة عَنِ المُحَاسَبَة المَالِيَّة ١٢٣"}'
```

```json
{
  "input": "الأَسْئِلَةُ المُتَكَرِّرَة عَنِ المُحَاسَبَة المَالِيَّة ١٢٣",
  "normalized": "الاسئلة المتكررة عن المحاسبة المالية 123",
  "inputLength": 61,
  "outputLength": 40,
  "changed": true,
  "options": {
    "removeDiacritics": true,
    "removeTatweel": true,
    "unifyAlef": true,
    "unifyHamzaSeats": false,
    "taMarbutaToHa": false,
    "alefMaqsuraToYa": true,
    "arabicDigitsToAscii": true,
    "collapseWhitespace": true,
    "removePunctuation": false,
    "lowercaseLatin": true
  }
}
```

The response echoes the effective options, so a caller always knows which rules produced the output. Any option you leave out keeps its default. A field the API does not know is a `400` with `unknown field '<name>'`, so a misspelled option cannot look like a successful no-op.

### Tokenize

```bash
curl -s -X POST http://localhost:8080/api/v1/tokenize \
  -H 'Content-Type: application/json' \
  -d '{"text":"مرحبا، بالعالم! كيف حالك؟"}'
```

```json
{
  "tokens": [
    { "text": "مرحبا", "start": 0, "end": 5 },
    { "text": "بالعالم", "start": 7, "end": 14 },
    { "text": "كيف", "start": 16, "end": 19 },
    { "text": "حالك", "start": 20, "end": 24 }
  ],
  "count": 4
}
```

### Index and search

```bash
curl -s -X POST http://localhost:8080/api/v1/documents \
  -H 'Content-Type: application/json' \
  -d '{"id":"doc-vat","title":"ضريبة القيمة المضافة في مصر","text":"تُحسب ضريبة القيمة المضافة بنسبة ١٤٪ على معظم السلع والخدمات."}'

# q must be URL-encoded: Tomcat rejects raw UTF-8 in the request target
curl -s -G --data-urlencode "q=الضريبة" http://localhost:8080/api/v1/search
```

```json
{
  "query": "الضريبة",
  "totalMatched": 1,
  "returned": 1,
  "hits": [
    {
      "id": "doc-vat",
      "title": "ضريبة القيمة المضافة في مصر",
      "score": 3.0,
      "snippet": {
        "text": "تُحسب ضريبة القيمة المضافة بنسبة ١٤٪ على معظم السلع والخدمات، وتُسجَّل الفواتير في الإقرار الشهري.",
        "highlights": [{ "start": 6, "end": 11 }],
        "truncatedStart": false,
        "truncatedEnd": false
      }
    }
  ]
}
```

The query was `الضريبة` (with the definite article) and the document says `ضريبة`; both forms match. The highlight points at the original characters, harakat and tatweel included, and `start`/`end` index into `snippet.text`. When neither `truncatedStart` nor `truncatedEnd` is true, `snippet.text` is the whole stored text and those offsets are also offsets into the document.

## Normalization rules

| Option | Default | Example |
| --- | --- | --- |
| `removeDiacritics` | `true` | `مُحَمَّدٌ` → `محمد` |
| `removeTatweel` | `true` | `محـــمد` → `محمد` |
| `unifyAlef` | `true` | `أحمد إبراهيم آدم ٱلله` → `احمد ابراهيم ادم الله` |
| `unifyHamzaSeats` | `false` | `مسؤول` → `مسوول` (search pass only) |
| `taMarbutaToHa` | `false` | `مدرسة` → `مدرسه` (search pass only) |
| `alefMaqsuraToYa` | `true` | `مصطفى` → `مصطفي` |
| `arabicDigitsToAscii` | `true` | `١٢٣` and `۱۲۳` → `123` |
| `collapseWhitespace` | `true` | `نص   عربي` → `نص عربي` |
| `removePunctuation` | `false` | `مرحبا، بالعالم!` → `مرحبا بالعالم` |
| `lowercaseLatin` | `true` | `Spring Boot` → `spring boot` |

Bidi controls, zero width joiners and the byte order mark are always removed: they are invisible and they break matching.

The defaults are the conservative ones — nothing that changes how a word reads is on by default. The index uses a stricter pass internally (all ten rules) so that search is insensitive to every difference listed above.

## How ranking works

Matching is substring matching over the normalized text, which is what lets a query for `كتاب` find `الكتاب` without a stemmer. A query word also matches when the definite article `ال` is the only difference.

- a term found in the title adds **3**
- a term found only in the body adds **1**
- a query of two or more words that appears as one phrase in the body adds **2**
- a document is returned only when **every** query term is present
- ties are broken by document id, so the same query always returns the same order

Snippets are cut from the original document around the first match, never from the normalized text, and `highlights` holds the ranges a client should emphasize.

## Errors

Every failure is an [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem document. See [docs/errors.md](docs/errors.md) for the full list.

```json
{
  "type": "https://github.com/youssef50505/matn/blob/main/docs/errors.md#document-not-found",
  "title": "Document not found",
  "titleAr": "المستند غير موجود",
  "status": 404,
  "detail": "no document with id 'does-not-exist'"
}
```

## Tests

```bash
./mvnw test
```

68 tests, all passing:

| Suite | Tests | What it covers |
| --- | --- | --- |
| `ArabicNormalizerTest` | 20 | every rule, the offset map back to the original, idempotence, empty input |
| `ArabicTokenizerTest` | 6 | Arabic punctuation, offsets, harakat inside a word |
| `DocumentIndexTest` | 14 | spelling-insensitive matching, ranking, phrase bonus, tie-breaks, snippet cutting, index limits, re-indexing on replace |
| `ApiIntegrationTest` | 19 | the whole HTTP surface against a running context: payloads, status codes, problem documents, OpenAPI, the playground, health |
| `IndexLimitApiTest` | 2 | a context configured for a single document, to reach the full-index branch |
| `RequestValidationTest` | 6 | an unknown field, a parameter that is not a number, a missing parameter |
| `MatnApplicationTests` | 1 | the context loads |

CI runs `./mvnw verify` on JDK 21 for every push and pull request, uploads the jar as an artifact, and builds the container image to prove the Dockerfile still works.

## Configuration

Every value can come from the environment, so the same jar runs unchanged in any environment. `.env.example` lists the names.

| Environment variable | Property | Default | Meaning |
| --- | --- | --- | --- |
| `SERVER_PORT` | `server.port` | `8080` | HTTP port |
| `MATN_INDEX_MAX_DOCUMENTS` | `matn.index.max-documents` | `10000` | Documents one instance keeps before it answers `409 Index is full` |
| `SPRING_PROFILES_ACTIVE` | - | unset | `prod` turns Swagger UI and `/v3/api-docs` off and hides error details |

## Deploy / production

Everything in this section was run on 2026-12-08 against this commit. The numbers are from that run, not estimates.

Prerequisites: JDK 21 (verified with Temurin 21.0.13.1) and Maven 3.9 (verified with 3.9.9). Nothing else: the service has no database and no external dependency.

**1. Build the artifact.** The build runs the 68 tests; a red test fails the build.

```bash
mvn -B clean package
```

Artifact: `target/matn-1.0.0.jar`, 27.8 MB, an executable Spring Boot fat jar (dependencies live under `BOOT-INF/lib`, so `java -jar` runs it with no classpath setup). Build time on a 1 vCPU machine with a warm Maven cache: 18 s.

**2. Configure it from the environment.** Copy `.env.example`, export what you need:

```bash
export SERVER_PORT=8080
export MATN_INDEX_MAX_DOCUMENTS=10000
export SPRING_PROFILES_ACTIVE=prod
```

**3. Run it.**

```bash
java -XX:MaxRAMPercentage=75 -jar target/matn-1.0.0.jar
```

**4. Prove it is up.**

```bash
curl -fsS http://localhost:8080/actuator/health
# {"groups":["liveness","readiness"],"status":"UP"}
```

`/actuator/health` is the endpoint for a load balancer, Kubernetes probe or container healthcheck; the `liveness` and `readiness` groups are enabled. SIGTERM triggers a graceful shutdown that finishes in-flight requests (`server.shutdown=graceful`, 20 s drain timeout). Verified in the run log: `Commencing graceful shutdown. Waiting for active requests to complete`, then `Graceful shutdown complete`.

With `SPRING_PROFILES_ACTIVE=prod`, Swagger UI answers `404` while the playground at `/` still answers `200`; both were checked in the same run.

**5. Container.** The `Dockerfile` builds the same jar in a multi-stage Temurin 21 image, runs it as a non-root user and healthchecks `/actuator/health`:

```bash
docker build -t matn:1.0.0 .
docker run --rm -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod matn:1.0.0
```

Docker is not installed on the machine where this section was verified, so the container path is built from the Dockerfile but was not executed there. The jar path in steps 1-4 was executed and its output is quoted above.

## Project layout


```
src/main/java/io/github/youssef50505/matn/
  chars/        Arabic character classes, written as explicit code points
  normalize/    the normalizer, its options and the normalized text with its offset map
  tokenize/     word splitting with offsets
  search/       the in-memory index, ranking and snippet building
  web/          controllers, request/response records, problem documents
  config/       properties, limits and the OpenAPI description
src/main/resources/static/   the playground (vanilla HTML, CSS and JavaScript)
```

## Known limits

The service is deliberately small, and the limits are tracked as issues rather than hidden:

- no stemming or root extraction — matching is substring based, so `كتابة` does not find `كاتب`
- the index lives in memory, so a restart empties it and a second instance does not share it
- no rate limiting; put it behind a proxy if you expose it publicly
- no authentication; it is a library-shaped service meant to sit inside a trusted network

## License

MIT — see [LICENSE](LICENSE).
