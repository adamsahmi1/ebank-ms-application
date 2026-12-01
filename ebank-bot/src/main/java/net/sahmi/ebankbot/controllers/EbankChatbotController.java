package net.sahmi.ebankbot.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.MemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SuppressWarnings("removal")
@RestController
public class EbankChatbotController {
    private final ChatClient chatClient;

    public EbankChatbotController(ChatClient.Builder builder, ChatMemory chatMemory) {
        this.chatClient = builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam(defaultValue = "Bonjour") String query) {
        return chatClient.prompt(query)
                .advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, "default"))
                .call()
                .content();
    }
}