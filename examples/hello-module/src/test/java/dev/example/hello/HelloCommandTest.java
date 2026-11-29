package dev.example.hello;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** MockBukkit test: real Bukkit players and permissions, fake Sentrix services. */
class HelloCommandTest {

    private ServerMock server;
    private Fakes.Data data;
    private Fakes.Alerts alerts;
    private HelloCommand command;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        data = new Fakes.Data();
        alerts = new Fakes.Alerts();
        Fakes.BundledMessages messages = new Fakes.BundledMessages();
        Reports reports = new Reports(new Fakes.Suspicion(), alerts, messages, data,
                new HelloSettings(2.0, 60, 4, false), System::currentTimeMillis);
        command = new HelloCommand(messages, data, reports, null);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static String next(PlayerMock player) {
        return PlainTextComponentSerializer.plainText().serialize(player.nextComponentMessage());
    }

    // region:command-test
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
    // endregion:command-test

    @Test
    void missingArgumentsShowUsage() {
        PlayerMock alex = server.addPlayer("Alex");
        alex.setOp(true);
        assertFalse(command.execute(alex, "hello", new String[]{"report", "Steve"}));
        assertFalse(command.execute(alex, "hello", new String[]{"unknown"}));
    }

    @Test
    void tabCompletesSubcommandsAndOnlinePlayers() {
        PlayerMock alex = server.addPlayer("Alex");
        server.addPlayer("Steve");
        assertEquals(List.of("report"), command.tabComplete(alex, "hello", new String[]{"re"}));
        assertEquals(List.of("Steve"), command.tabComplete(alex, "hello", new String[]{"report", "St"}));
    }
}
