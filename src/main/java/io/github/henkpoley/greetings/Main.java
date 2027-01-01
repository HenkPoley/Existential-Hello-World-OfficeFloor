package io.github.henkpoley.greetings;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class Main {
    private static final String USAGE = """
            java -jar hello-officefloor.jar [--minutes] [--veto=1..13]
              --minutes   Send the committee record to stderr.
              --veto=N    Instruct the chair to vote against office N.
                          Office 6 handles the space. Office 13 handles the newline.
              --help      Display this notice without convening a committee.
            """;

    public static void main(String[] args) {
        // Exit without closing the building. OfficeFloor 4.2.0 waits forever for a stuck committee member,
        // and by now the greeting has been printed or refused.
        System.exit(run(args));
    }

    private static int run(String[] args) {
        int veto = 0;
        boolean minutes = false;
        for (String arg : args) {
            if (arg.equals("--help")) {
                System.out.print(USAGE);
                return 0;
            } else if (arg.equals("--minutes")) {
                minutes = true;
            } else if (arg.matches("--veto=([1-9]|1[0-3])") && veto == 0) {
                veto = Integer.parseInt(arg.substring(7));
            } else {
                System.err.print(USAGE);
                return 2;
            }
        }
        try {
            // The supervisor gives up first. Three attempts take at most 30 seconds.
            greet(minutes, veto).get(40, TimeUnit.SECONDS);
            return 0;
        } catch (ExecutionException ex) {
            if (ex.getCause() instanceof MotionRejectedException rejection) {
                System.err.println("Greeting denied. " + rejection.getMessage());
            } else {
                System.err.println("The Department could not complete its work. " + ex.getCause().getMessage());
            }
        } catch (TimeoutException ex) {
            System.err.println("Greeting denied. The Department has adjourned without a decision.");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.err.println("The hearing was interrupted.");
        } catch (Exception ex) {
            System.err.println("The Department could not complete its work. " + ex);
        }
        return 1;
    }

    /** Works on another thread, so the time limit also applies to a step that gets stuck at once. */
    private static CompletableFuture<Void> greet(boolean minutes, int veto) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return Department.open().submit(System.out, minutes ? System.err : null, veto);
            } catch (Exception ex) {
                throw new CompletionException(ex);
            }
        }).thenCompose(greeting -> greeting);
    }

    private Main() { }
}
