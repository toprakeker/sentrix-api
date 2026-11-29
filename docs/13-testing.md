# Testing

The Sentrix core is not needed for tests. A module only talks to interfaces (`ModuleContext`, `AlertService`,
`SuspicionService`, `DataNamespace`, ...), so tests can hand it small fakes.

Both example modules use JUnit 5 and [MockBukkit](https://github.com/MockBukkit/MockBukkit) with this setup
(main code compiles against paper-api 1.20.1 for Java 17, tests against 1.21.11 on Java 21, which MockBukkit needs):

```groovy
dependencies {
    compileOnly 'com.github.toprakeker:sentrix-api:v0.1.0'
    compileOnly 'io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT'

    testImplementation 'com.github.toprakeker:sentrix-api:v0.1.0'
    testImplementation 'io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT'
    testImplementation 'org.junit.jupiter:junit-jupiter:5.11.4'
    testImplementation 'org.mockbukkit.mockbukkit:mockbukkit-v1.21:4.116.3'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}

tasks.named('compileTestJava') { options.release = 21 }
tasks.named('test') { useJUnitPlatform() }
```

## 1. Keep logic away from the server

Pass what a class needs into its constructor (services, settings, a clock as `LongSupplier`), so it can be tested
without any server. The hello module's `Reports` takes the suspicion and alert services, a data namespace, its
settings and a clock; the test moves the clock forward to check the cooldown.

<!-- snippet: examples/hello-module/src/test/java/dev/example/hello/ReportsTest.java#reports-test -->
```java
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
```

The fakes are about 150 lines for all services together:
[`Fakes.java`](../examples/hello-module/src/test/java/dev/example/hello/Fakes.java).

The grim module does the same: `FlagProcessor` gets a clock and a "report" function instead of the
`SuspicionService`, and `GrimSettings.parse` takes a `ConfigurationSection` and a warning callback. Its tests
(`FlagProcessorTest`, `GrimSettingsTest`, `GrimAlertFactoryTest`, `ThresholdListenerTest`) need no server.

## 2. MockBukkit for code that needs Bukkit

When code uses players, permissions or `Bukkit.*`, start a MockBukkit server per test. Messages sent to a
`PlayerMock` can be read back:

<!-- snippet: examples/hello-module/src/test/java/dev/example/hello/HelloCommandTest.java#command-test -->
```java
@Test
void helloCountsGreetingsInThePlayerDataStore() {
    PlayerMock alex = server.addPlayer("Alex");
    command.execute(alex, "hello", new String[0]);
    command.execute(alex, "hello", new String[0]);
    assertEquals("Hello Alex! You said hello 1 time(s).", next(alex));
    assertEquals("Hello Alex! You said hello 2 time(s).", next(alex));
    assertEquals("2", data.get(alex.getUniqueId(), "greetings", "0"));
}

@Test
void reportNeedsItsOwnPermission() {
    PlayerMock alex = server.addPlayer("Alex");
    server.addPlayer("Steve");
    command.execute(alex, "hello", new String[]{"report", "Steve", "flying"});
    assertEquals("You do not have permission to do that.", next(alex));
    assertTrue(alerts.raised.isEmpty());

    alex.addAttachment(MockBukkit.createMockPlugin(), HelloCommand.PERMISSION_REPORT, true);
    command.execute(alex, "hello", new String[]{"report", "Steve", "flying", "around"});
    assertEquals("Thanks, staff were told about Steve. (case #1)", next(alex));
    assertEquals("Reason: flying around", alerts.raised.get(0).details().get(0));
}
```

## 3. Faking the ModuleContext

To run `onLoad`/`onEnable` themselves, the grim module's
[`GrimModuleTest`](../examples/grim-module/src/test/java/dev/toprak/sentrix/grim/GrimModuleTest.java) builds a
`ModuleContext` with `java.lang.reflect.Proxy`: `plugin()` returns a MockBukkit plugin named `Sentrix`
(`MockBukkit.createMockPlugin("Sentrix")`), `config()` loads the bundled `config.yml`, `registerListener` and
`runTask` record their argument, and every service is a stub. The test then checks that the module logs one line and
registers nothing when GrimAC is missing, and that a GrimAC plugin without usable API classes does not throw.

## 4. Check the bundled files

A typo in `module.yml` or a missing message key only shows on a real server. A short test catches it at build time;
see [`BundledResourcesTest`](../examples/grim-module/src/test/java/dev/toprak/sentrix/grim/BundledResourcesTest.java):
it parses `config.yml` with the real settings parser, checks that `messages.yml` has every key the code uses, and that
the `main` class of `module.yml` exists and implements `SentrixModule`.

## 5. Try it on a server

Tests do not replace one real start: copy Sentrix and your jar onto a throwaway Paper server of the oldest and the
newest supported version, check `/sentrix modules` and run your commands. The grim module has a bot script for this
in [`examples/grim-module/e2e`](../examples/grim-module/e2e).
