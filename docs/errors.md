# Errors

Every error is an [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem document. The
`type` field points at a section of this page, `title` is the English title, `titleAr` is the
Arabic one, and `detail` says what went wrong with this particular request.

```json
{
  "type": "https://github.com/youssef50505/matn/blob/main/docs/errors.md#document-not-found",
  "title": "Document not found",
  "titleAr": "المستند غير موجود",
  "status": 404,
  "detail": "no document with id 'doc-42'",
  "instance": "/api/v1/documents/doc-42"
}
```

| Status | `title` | When it happens |
| --- | --- | --- |
| 400 | `Invalid request` | A field is missing, blank or longer than the limit. `errors` lists each field. |
| 400 | `Unreadable request` | The body is not JSON this endpoint can read. |
| 400 | `Invalid parameter` | A query parameter is missing or has the wrong type. |
| 400 | `Invalid query` | The search query has no letters or digits, or is longer than 1000 characters. |
| 404 | `Document not found` | No document is stored under that id. |
| 409 | `Document already exists` | `POST /api/v1/documents` reused an id. Use `PUT` to replace. |
| 409 | `Index is full` | The instance already holds `matn.index.max-documents` documents. |

## invalid-request

A validation failure. `errors` carries one entry per rejected field:

```json
{
  "title": "Invalid request",
  "status": 400,
  "errors": [
    { "field": "text", "message": "text is required" }
  ]
}
```

A field the API does not know is rejected the same way, with the field name in `detail`:

```json
{
  "title": "Invalid request",
  "status": 400,
  "detail": "unknown field 'taMarbutaToHa'"
}
```

## unreadable-body

The request body could not be parsed, for example because a JSON value has the wrong type.

## invalid-parameter

A required query parameter is missing, or a numeric one does not hold a number.

## invalid-query

The query normalized down to nothing: punctuation only, or whitespace only.

## document-not-found

The id in the path is not in the index. It may never have existed, or it may have been deleted.

## document-exists

`POST /api/v1/documents` was called with an id that is already taken. Replacing an existing
document is a `PUT /api/v1/documents/{id}`.

## index-full

The in-memory index reached `matn.index.max-documents` (10000 by default). Delete a document
first, or raise the limit for the instance.
