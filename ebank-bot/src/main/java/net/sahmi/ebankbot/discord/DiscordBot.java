package net.sahmi.ebankbot.discord;

import com.zgamelogic.discord.annotations.DiscordController;
import com.zgamelogic.discord.annotations.DiscordMapping;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.sahmi.ebankbot.agents.EbankAgent;

@DiscordController
public class DiscordBot {
    private final EbankAgent agent;

    public DiscordBot(EbankAgent agent) {
        this.agent = agent;
    }

    @DiscordMapping
    public void perform(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return; // ignorer les messages des bots (dont le sien)
        String query = event.getMessage().getContentRaw();
        String response = agent.chat(query);
        event.getChannel().sendMessage(response).queue();
    }
}