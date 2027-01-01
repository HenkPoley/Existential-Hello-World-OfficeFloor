package io.github.henkpoley.greetings;

/** An office crashed. Unlike a veto, this is worth another try. */
final class RegionFailedException extends Exception {
    private static final long serialVersionUID = 1L;

    RegionFailedException(Bureau bureau, Throwable cause) {
        super(bureau.office + " could not finish its hearing: " + cause, cause);
    }
}
