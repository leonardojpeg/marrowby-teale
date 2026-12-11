package com.marrowbyteale.common.error;

import java.util.List;

/** A rule refused the request; {@link ProblemDetailsAdvice} turns it into the problem body of its code. */
public class MarrowbyTealeException extends RuntimeException {

    private final ProblemCode code;
    private final transient List<FieldProblem> errors;

    public MarrowbyTealeException(ProblemCode code, String detail) {
        this(code, detail, List.of());
    }

    public MarrowbyTealeException(ProblemCode code, String detail, List<FieldProblem> errors) {
        super(detail);
        this.code = code;
        this.errors = List.copyOf(errors);
    }

    public ProblemCode code() {
        return code;
    }

    public List<FieldProblem> errors() {
        return errors;
    }
}
