package com.marrowbyteale.common.error;

import java.util.List;

/** A 409: a uniqueness clash or a state that does not allow the change; names the field when there is one. */
public class ConflictException extends MarrowbyTealeException {

    public ConflictException(ProblemCode code, String field, String detail) {
        super(code, detail, field == null ? List.of() : List.of(new FieldProblem(field, detail)));
    }
}
