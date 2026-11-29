package dev.example.hello;

import dev.toprak.sentrix.api.alert.Alert;
import dev.toprak.sentrix.api.alert.AlertAction;
import dev.toprak.sentrix.api.alert.AlertSeverity;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Plain unit test: no server needed, the services are fakes. */
// region:reports-test
class ReportsTest {

    private final Fakes.Suspicion suspicion = new Fakes.Suspicion();
    private final Fakes.Alerts alerts = new Fakes.Alerts();
    private final Fakes.Data data = new Fakes.Data();
    private final AtomicLong clock = new AtomicLong(1_000_000);
    private final Reports reports = new Reports(suspicion, alerts, new Fakes.BundledMessages(), data,
            new HelloSettings(2.0, 60, 4, false), clock::get);

    private final UUID alex = UUID.randomUUID();
    private final UUID steve = UUID.randomUUID();

    @Test
    void reportAddsWeightAndRaisesAnAlertWithButtons() {
        Reports.Outcome out = reports.file(alex, "Alex", steve, "Steve", "flying");
        assertEquals(Reports.Result.FILED, out.result());
        assertEquals(2.0, suspicion.score(steve));
        assertEquals(1, alerts.raised.size());
        Alert alert = alerts.raised.get(0);
        assertEquals("hello", alert.source());
        assertEquals("Alex reported Steve", alert.title());
        assertEquals(AlertSeverity.WARNING, alert.severity());
        assertEquals(steve, alert.playerId());
        assertEquals("/spectate Steve", alert.actions().get(0).command());
        assertTrue(alert.actions().stream().map(AlertAction::command).anyMatch("/freeze Steve"::equals));
        assertEquals("Reason: flying", alert.details().get(0));
    }

    @Test
    void secondReportWithinTheCooldownIsRefused() {
        reports.file(alex, "Alex", steve, "Steve", "flying");
        clock.addAndGet(20_000);
        Reports.Outcome out = reports.file(alex, "Alex", steve, "Steve", "again");
        assertEquals(Reports.Result.COOLDOWN, out.result());
        assertEquals(40, out.secondsLeft());
        clock.addAndGet(40_000);
        assertEquals(Reports.Result.FILED, reports.file(alex, "Alex", steve, "Steve", "again").result());
    }
    // endregion:reports-test

    @Test
    void reportThatReachesTheThresholdIsCritical() {
        suspicion.threshold = 4.0;
        reports.file(null, "console", steve, "Steve", "one");
        reports.file(null, "console", steve, "Steve", "two");
        assertEquals(AlertSeverity.CRITICAL, alerts.raised.get(1).severity());
    }

    @Test
    void playersCannotReportThemselves() {
        assertEquals(Reports.Result.SELF, reports.file(alex, "Alex", alex, "Alex", "test").result());
        assertTrue(alerts.raised.isEmpty());
    }
}
