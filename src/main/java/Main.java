import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class Main {

    public static void main(String[] args) {

        // Read token from environment variable (DO NOT hardcode)
        String token = System.getenv("DISCORD_TOKEN");

        if (token == null || token.isEmpty()) {
            System.out.println("ERROR: DISCORD_TOKEN is not set!");
            System.out.println("Set it using:");
            System.out.println("export DISCORD_TOKEN=your_token_here");
            return;
        }

        try {
            JDABuilder.createDefault(token)
                    .enableIntents(
                            GatewayIntent.GUILD_MEMBERS,
                            GatewayIntent.GUILD_MESSAGES,
                            GatewayIntent.MESSAGE_CONTENT
                    )
                    .addEventListeners(
                            new LurkerBot(new ActivityStore())
                    )
                    .build();

            System.out.println("Bot is starting...");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}