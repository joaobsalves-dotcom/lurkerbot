import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.io.FileWriter;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;

public class LurkerBot extends ListenerAdapter {

    private final ActivityStore store;

    // tracks whether scan finished
    private volatile boolean scanComplete = false;

    // simple anti-spam cooldown
    private long lastCommandTime = 0;

    public LurkerBot(ActivityStore store) {
        this.store = store;
    }

    // =========================
    // SERVER HISTORY SCAN
    // =========================
    @Override
    public void onReady(ReadyEvent event) {

        new Thread(() -> {

            System.out.println("Starting scan...");

            // only scan last 6 months
            OffsetDateTime cutoffDate =
                    OffsetDateTime.now().minus(6, ChronoUnit.MONTHS);

            try {

                for (var guild : event.getJDA().getGuilds()) {

                    System.out.println("Guild: " + guild.getName());

                    for (TextChannel channel : guild.getTextChannels()) {

                        System.out.println("Scanning channel: " + channel.getName());

                        channel.getIterableHistory()

                                .forEachAsync(msg -> {

                                    // stop scanning old messages
                                    if (msg.getTimeCreated().isBefore(cutoffDate)) {
                                        return false;
                                    }

                                    // ignore bots
                                    if (!msg.getAuthor().isBot()) {
                                        store.markActive(msg.getAuthor().getId());
                                    }

                                    return true;
                                })

                                .join();

                        // prevent rate limits
                        try {
                            Thread.sleep(1200);
                        } catch (InterruptedException ignored) {}
                    }
                }

                scanComplete = true;

                System.out.println("SCAN COMPLETE");

                System.out.println(
                        "Tracked active users: "
                                + store.getAllActiveUsers().size()
                );

            } catch (Exception e) {
                e.printStackTrace();
            }

        }).start();
    }

    // =========================
    // MESSAGE HANDLER
    // =========================
    @Override
    public void onMessageReceived(MessageReceivedEvent event) {

        // ignore bots
        if (event.getAuthor().isBot()) return;

        // track all NEW messages live
        store.markActive(event.getAuthor().getId());

        String msg = event.getMessage().getContentRaw();

        // only handle these commands
        if (!msg.equalsIgnoreCase("!lurkers")
                && !msg.equalsIgnoreCase("!exportlurkers")) {
            return;
        }

        // anti-spam cooldown
        if (System.currentTimeMillis() - lastCommandTime < 3000) {
            return;
        }

        lastCommandTime = System.currentTimeMillis();

        // scan still running
        if (!scanComplete) {

            event.getChannel().sendMessage(
                    "Still scanning server history... please wait."
            ).queue();

            return;
        }

        // commands
        if (msg.equalsIgnoreCase("!lurkers")) {
            showLurkers(event);
        }

        if (msg.equalsIgnoreCase("!exportlurkers")) {
            exportCSV(event);
        }
    }

    // =========================
    // SHOW LURKERS
    // joined within last 6 months
    // AND never talked
    // =========================
    private void showLurkers(MessageReceivedEvent event) {

        Set<String> active = store.getAllActiveUsers();

        OffsetDateTime cutoffDate =
                OffsetDateTime.now().minus(6, ChronoUnit.MONTHS);

        long lurkers = event.getGuild().getMembers().stream()

                // ignore bots
                .filter(m -> !m.getUser().isBot())

                // joined within last 6 months
                .filter(m ->
                        m.getTimeJoined().isAfter(cutoffDate)
                )

                // never talked
                .filter(m ->
                        !active.contains(m.getId())
                )

                .count();

        event.getChannel().sendMessage(
                "Members who joined in last 6 months and never talked: "
                        + lurkers
        ).queue();
    }

    // =========================
    // EXPORT CSV
    // =========================
    private void exportCSV(MessageReceivedEvent event) {

        Set<String> active = store.getAllActiveUsers();

        OffsetDateTime cutoffDate =
                OffsetDateTime.now().minus(6, ChronoUnit.MONTHS);

        String fileName = "lurkers.csv";

        try (FileWriter writer = new FileWriter(fileName)) {

            writer.write("id,name,joined\n");

            event.getGuild().getMembers().stream()

                    // ignore bots
                    .filter(m -> !m.getUser().isBot())

                    // joined within last 6 months
                    .filter(m ->
                            m.getTimeJoined().isAfter(cutoffDate)
                    )

                    // never talked
                    .filter(m ->
                            !active.contains(m.getId())
                    )

                    .forEach(m -> {

                        try {

                            writer.write(
                                    m.getId()
                                            + ","
                                            + m.getEffectiveName()
                                            + ","
                                            + m.getTimeJoined()
                                            + "\n"
                            );

                        } catch (Exception ignored) {}
                    });

        } catch (Exception e) {

            event.getChannel().sendMessage(
                    "Export failed."
            ).queue();

            return;
        }

        event.getChannel().sendMessage(
                "CSV created successfully: " + fileName
        ).queue();
    }
}