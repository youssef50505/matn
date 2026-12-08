package io.github.youssef50505.matn.web;

import io.github.youssef50505.matn.error.DocumentAlreadyExistsException;
import io.github.youssef50505.matn.error.DocumentNotFoundException;
import io.github.youssef50505.matn.error.IndexFullException;
import io.github.youssef50505.matn.error.InvalidQueryException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.databind.exc.UnrecognizedPropertyException;
import org.springframework.util.ClassUtils;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Turns every error into an RFC 9457 problem document, with an Arabic title next to the
 * English one so a client can show the message in either language.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final String TYPE_BASE = "https://github.com/youssef50505/matn/blob/main/docs/errors.md#";

    @ExceptionHandler(DocumentNotFoundException.class)
    public ProblemDetail documentNotFound(DocumentNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "Document not found", "المستند غير موجود", exception.getMessage(), "document-not-found");
    }

    @ExceptionHandler(DocumentAlreadyExistsException.class)
    public ProblemDetail documentAlreadyExists(DocumentAlreadyExistsException exception) {
        return problem(HttpStatus.CONFLICT, "Document already exists", "المستند موجود بالفعل", exception.getMessage(), "document-exists");
    }

    @ExceptionHandler(IndexFullException.class)
    public ProblemDetail indexFull(IndexFullException exception) {
        ProblemDetail problem = problem(HttpStatus.CONFLICT, "Index is full", "الفهرس ممتلئ", exception.getMessage(), "index-full");
        problem.setProperty("maxDocuments", exception.maxDocuments());
        return problem;
    }

    @ExceptionHandler(InvalidQueryException.class)
    public ProblemDetail invalidQuery(InvalidQueryException exception) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid query", "استعلام غير صالح", exception.getMessage(), "invalid-query");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail invalidBody(MethodArgumentNotValidException exception) {
        ProblemDetail problem = problem(
                HttpStatus.BAD_REQUEST, "Invalid request", "طلب غير صالح", "one or more fields are invalid", "invalid-request");
        List<Map<String, String>> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage() == null ? "invalid value" : error.getDefaultMessage()))
                .toList();
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail unreadableBody(HttpMessageNotReadableException exception) {
        for (Throwable cause = exception.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof UnrecognizedPropertyException unrecognized) {
                // Jackson's own message names the Java class; the caller only needs the field.
                return problem(
                        HttpStatus.BAD_REQUEST,
                        "Invalid request",
                        "طلب غير صالح",
                        "unknown field '" + unrecognized.getPropertyName() + "'",
                        "invalid-request");
            }
        }
        return problem(
                HttpStatus.BAD_REQUEST, "Unreadable request", "تعذر قراءة الطلب", "the request body is not valid JSON for this endpoint", "unreadable-body");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail missingParameter(MissingServletRequestParameterException exception) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "Invalid parameter",
                "معامل غير صالح",
                "parameter '" + exception.getParameterName() + "' is required",
                "invalid-parameter");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail badParameter(MethodArgumentTypeMismatchException exception) {
        // exception.getMessage() carries Java type names such as
        // "Failed to convert value of type 'java.lang.String' to required type 'int'".
        Class<?> required = exception.getRequiredType();
        String expected = required != null
                && Number.class.isAssignableFrom(ClassUtils.resolvePrimitiveIfNecessary(required))
                ? "must be a number"
                : "has an invalid value";
        return problem(
                HttpStatus.BAD_REQUEST,
                "Invalid parameter",
                "معامل غير صالح",
                "parameter '" + exception.getName() + "' " + expected,
                "invalid-parameter");
    }

    private static ProblemDetail problem(
            HttpStatus status, String title, String titleAr, String detail, String anchor) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create(TYPE_BASE + anchor));
        problem.setProperty("titleAr", titleAr);
        return problem;
    }
}
