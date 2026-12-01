package net.sahmi.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import net.sahmi.ebankbot.agents.EbankAgent;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
public class TelegramBot extends TelegramLongPollingBot {
    private final EbankAgent agent;

    public TelegramBot(EbankAgent agent, @Value("${telegram.token}") String token) {
        super(token);
        this.agent = agent;
    }

    @PostConstruct
    public void register() throws TelegramApiException {
        new TelegramBotsApi(DefaultBotSession.class).registerBot(this);
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;
        long chatId = update.getMessage().getChatId();
        try {
            sendTyping(chatId); // affiche "en train d'écrire..." pendant que le LLM réfléchit
            String response = agent.chat(new Prompt(update.getMessage().getText()));
            execute(new SendMessage(String.valueOf(chatId), response));
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendTyping(long chatId) throws TelegramApiException {
        SendChatAction action = new SendChatAction();
        action.setChatId(String.valueOf(chatId));
        action.setAction(ActionType.TYPING);
        execute(action);
    }

    @Override
    public String getBotUsername() {
        return "Ebank321_bot";
    }
}
