package com.marrowbyteale.common.error;

/** Unknown id, someone else's row or content the caller may not see: always the same 404. */
public class NotFoundException extends MarrowbyTealeException {

    public NotFoundException(String detail) {
        super(ProblemCode.NOT_FOUND, detail);
    }
}
