package com.marrowbyteale.common.error;

import java.util.List;
import java.util.Map;

/** A rule refused the request; {@link ProblemDetailsAdvice} turns it into the problem body of its code. */
public class MarrowbyTealeException extends RuntimeException {

    private final ProblemCode code;
    private final transient List<FieldProblem> errors;
    private final transient Map<String, Object> properties;

    public MarrowbyTealeException(ProblemCode code, String detail) {
        this(code, detail, List.of());
    }

    public MarrowbyTealeException(ProblemCode code, String detail, List<FieldProblem> errors) {
        this(code, detail, errors, Map.of());
    }

    /**
     * @param properties extra members of the problem body, such as the fresh challenge view of a
     *                   {@code CHALLENGE_CHANGED} or the current chance of a {@code CHANCE_CHANGED} (design §7.2)
     */
    public MarrowbyTealeException(ProblemCode code, String detail, List<FieldProblem> errors,
            Map<String, Object> properties) {
        super(detail);
        this.code = code;
        this.errors = List.copyOf(errors);
        this.properties = Map.copyOf(properties);
    }

    public ProblemCode code() {
        return code;
    }

    public List<FieldProblem> errors() {
        return errors;
    }

    public Map<String, Object> properties() {
        return properties;
    }
}
