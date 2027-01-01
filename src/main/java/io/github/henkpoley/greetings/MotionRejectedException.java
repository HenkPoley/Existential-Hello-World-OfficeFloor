package io.github.henkpoley.greetings;

/** The committee worked correctly and said no. */
final class MotionRejectedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    MotionRejectedException(String reason) { super(reason); }
}
