package io.github.henkpoley.greetings;

/** The committee worked correctly and said no. Checked, so the YAML can route it. */
final class MotionRejectedException extends Exception {
    private static final long serialVersionUID = 1L;

    MotionRejectedException(String reason) { super(reason); }
}
