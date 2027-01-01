package io.github.henkpoley.greetings;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import net.officefloor.activity.compose.ComposeConfiguration;
import net.officefloor.activity.compose.FunctionConfiguration;

class ProcedureTest {
    private static void step(ComposeConfiguration procedure, String name, Class<?> type, String next) {
        var function = new FunctionConfiguration();
        function.setClassName(type.getName());
        function.setNext(next);
        procedure.setFunction(name, function);
    }

    private static String refusal(ComposeConfiguration procedure) {
        return assertThrows(IllegalStateException.class,
                () -> Procedure.requireEnding(procedure, PublishGreeting.class)).getMessage();
    }

    @Test
    void aCompleteProcedureIsAccepted() {
        var procedure = new ComposeConfiguration();
        step(procedure, "file", FilePermits.class, "publish");
        step(procedure, "publish", PublishGreeting.class, null);
        assertDoesNotThrow(() -> Procedure.requireEnding(procedure, PublishGreeting.class));
    }

    @Test
    void aProcedureThatStopsHalfwayIsRefused() {
        var procedure = new ComposeConfiguration();
        step(procedure, "file", FilePermits.class, null);
        step(procedure, "publish", PublishGreeting.class, null);
        assertTrue(refusal(procedure).contains("stops at \"file\""));
    }

    @Test
    void aCircularProcedureIsRefused() {
        var procedure = new ComposeConfiguration();
        step(procedure, "file", FilePermits.class, "file");
        assertTrue(refusal(procedure).contains("circles"));
    }
}
