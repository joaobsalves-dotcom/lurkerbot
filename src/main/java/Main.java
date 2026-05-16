import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class Main {

    public static void main(String[] args) {

        // Load token from environment variable (safe for GitHub + VPS)
        String token = System.getenv("DISCORD_TOKEN");
        JDABuilder aDefault = JDABuilder.createDefault(token);
        if (token == null || token.isBlank()) {
            System.out.println("ERROR: DISCORD_TOKEN is not set.");
            System.out.println("Set it on your VPS with:");
            System.out.println("export DISCORD_TOKEN=your_token_here");
            return;
        }

        try {
            aDefault
                    .enableIntents(
                            GatewayIntent.GUILD_MEMBERS,
                            GatewayIntent.GUILD_MESSAGES,
                            GatewayIntent.MESSAGE_CONTENT
                    )
                    .addEventListeners(
                            new LurkerBot(new ActivityStore())
                    )
                    .build();

            System.out.println("Bot started successfully.");

        } catch (Exception e) {
            System.out.println("Failed to start bot:");
            e.printStackTrace();
        }
    }
}