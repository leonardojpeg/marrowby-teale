package com.marrowbyteale.common.error;

import com.marrowbyteale.common.RequestIdFilter;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.MDC;
import org.springframework.http.ProblemDetail;

/** Builds every RFC 9457 body of design §7.2, for the controller advice and for the security filters alike. */
public final class Problems {

    private Problems() {
    }

    public static ProblemDetail of(ProblemCode code, String detail, String instance, List<FieldProblem> errors) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.status(), detail);
        problem.setType(URI.create(code.typeUri()));
        problem.setTitle(code.title());
        if (instance != null) {
            problem.setInstance(URI.create(instance));
        }
        problem.setProperty("code", code.name());
        if (code == ProblemCode.VALIDATION_FAILED || !errors.isEmpty()) {
            problem.setProperty("errors", errors);
        }
        if (code == ProblemCode.INTERNAL_ERROR) {
            problem.setProperty("requestId", MDC.get(RequestIdFilter.MDC_KEY));
        }
        return problem;
    }

    /** The same body as a plain map, for code that writes JSON itself instead of through a message converter. */
    public static Map<String, Object> asMap(ProblemDetail problem) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", problem.getType().toString());
        body.put("title", problem.getTitle());
        body.put("status", problem.getStatus());
        body.put("detail", problem.getDetail());
        if (problem.getInstance() != null) {
            body.put("instance", problem.getInstance().toString());
        }
        if (problem.getProperties() != null) {
            body.putAll(problem.getProperties());
        }
        return body;
    }
}
