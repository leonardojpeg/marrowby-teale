package com.marrowbyteale.common.error;

/** One entry of a problem's {@code errors[]}: the request field (or parameter) and what is wrong with it. */
public record FieldProblem(String field, String message) {
}
