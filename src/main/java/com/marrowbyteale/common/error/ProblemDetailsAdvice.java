package com.marrowbyteale.common.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.InvalidTypeIdException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

/** Turns every exception that reaches Spring MVC into the RFC 9457 body of design §7.2, codes from §23. */
@RestControllerAdvice
public class ProblemDetailsAdvice {

    private static final Logger log = LoggerFactory.getLogger(ProblemDetailsAdvice.class);

    @ExceptionHandler(MarrowbyTealeException.class)
    ResponseEntity<ProblemDetail> handleRule(MarrowbyTealeException e, HttpServletRequest request) {
        ResponseEntity<ProblemDetail> response = problem(e.code(), e.getMessage(), request, e.errors());
        e.properties().forEach(response.getBody()::setProperty);
        return response;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> handleInvalidBody(MethodArgumentNotValidException e, HttpServletRequest request) {
        List<FieldProblem> errors = new ArrayList<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errors.add(new FieldProblem(error.getField(), error.getDefaultMessage()));
        }
        e.getBindingResult().getGlobalErrors()
                .forEach(error -> errors.add(new FieldProblem(error.getObjectName(), error.getDefaultMessage())));
        return validationFailed(errors, request);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ResponseEntity<ProblemDetail> handleInvalidParameters(HandlerMethodValidationException e,
            HttpServletRequest request) {
        List<FieldProblem> errors = new ArrayList<>();
        // A body validated together with a constrained path variable arrives here too; name its field, not "request".
        e.getParameterValidationResults().forEach(result -> result.getResolvableErrors().forEach(error ->
                errors.add(new FieldProblem(error instanceof FieldError field ? field.getField()
                        : result.getMethodParameter().getParameterName(), error.getDefaultMessage()))));
        return validationFailed(errors, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ProblemDetail> handleTypeMismatch(MethodArgumentTypeMismatchException e,
            HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isPage(request)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        return validationFailed(List.of(new FieldProblem(e.getName(), "Invalid value.")), request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<ProblemDetail> handleMissingParameter(MissingServletRequestParameterException e,
            HttpServletRequest request) {
        return validationFailed(List.of(new FieldProblem(e.getParameterName(), "Required.")), request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ProblemDetail> handleUnreadableBody(HttpMessageNotReadableException e,
            HttpServletRequest request) {
        return validationFailed(List.of(describe(e.getMostSpecificCause())), request);
    }

    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    ResponseEntity<ProblemDetail> handleNoResource(Exception e, HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        if (isPage(request)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        return problem(ProblemCode.NOT_FOUND, "No such resource.", request, List.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ProblemDetail> handleMethod(HttpRequestMethodNotSupportedException e,
            HttpServletRequest request) {
        return problem(ProblemCode.METHOD_NOT_ALLOWED, "Method " + e.getMethod() + " is not allowed here.", request,
                List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ProblemDetail> handleMediaType(HttpMediaTypeNotSupportedException e,
            HttpServletRequest request) {
        return problem(ProblemCode.UNSUPPORTED_MEDIA_TYPE, "Send application/json.", request, List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ProblemDetail> handleConstraint(DataIntegrityViolationException e, HttpServletRequest request) {
        log.debug("Constraint violation on {}", request.getRequestURI(), e);
        return problem(ProblemCode.CONFLICT, "The change clashes with existing data.", request, List.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> handleUnexpected(Exception e, HttpServletRequest request) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), e);
        return problem(ProblemCode.INTERNAL_ERROR, "Something went wrong.", request, List.of());
    }

    /**
     * A page request (anything outside {@code /api}) gets the HTML error page of {@code templates/error/} through the
     * container's error dispatch instead of a JSON problem body.
     */
    private static boolean isPage(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    private static ResponseEntity<ProblemDetail> validationFailed(List<FieldProblem> errors,
            HttpServletRequest request) {
        String detail = errors.size() == 1 ? "1 field is invalid." : errors.size() + " fields are invalid.";
        return problem(ProblemCode.VALIDATION_FAILED, detail, request, errors);
    }

    private static ResponseEntity<ProblemDetail> problem(ProblemCode code, String detail, HttpServletRequest request,
            List<FieldProblem> errors) {
        return ResponseEntity.status(code.status())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(Problems.of(code, detail, request.getRequestURI(), errors));
    }

    private static FieldProblem describe(Throwable cause) {
        if (cause instanceof InvalidTypeIdException) {
            return new FieldProblem("type", "Unknown or missing type.");
        }
        if (cause instanceof JacksonException jackson && !jackson.getPath().isEmpty()) {
            String field = path(jackson);
            if (jackson instanceof UnrecognizedPropertyException) {
                return new FieldProblem(field, "Unknown field.");
            }
            return new FieldProblem(field, "Invalid value.");
        }
        return new FieldProblem("body", "Send a valid JSON body.");
    }

    private static String path(JacksonException e) {
        StringBuilder path = new StringBuilder();
        for (JacksonException.Reference reference : e.getPath()) {
            if (reference.getPropertyName() != null) {
                if (!path.isEmpty()) {
                    path.append('.');
                }
                path.append(reference.getPropertyName());
            } else if (reference.getIndex() >= 0) {
                path.append('[').append(reference.getIndex()).append(']');
            }
        }
        return path.isEmpty() ? "body" : path.toString();
    }
}
