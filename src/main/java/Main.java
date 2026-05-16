import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class Main {

    public static void main(String[] args) throws Exception {

        ActivityStore store = new ActivityStore();

        JDABuilder.createDefault("MTUwNDk5MDM1ODYyMTI1Nzg0MQ.G0EBGI.5pNRu1cq3M0A9UP0q0Ncce0crZvLWHgS-pI8CQ")
                .enableIntents(
                        GatewayIntent.GUILD_MEMBERS,
                        GatewayIntent.GUILD_MESSAGES,
                        GatewayIntent.MESSAGE_CONTENT
                )
                .addEventListeners(new LurkerBot(store))
                .build();
    }
}