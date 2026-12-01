package net.sahmi.ebankbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.MemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@SuppressWarnings("removal")
@Service
public class EbankAgent {
    private final ChatClient chatClient;

    public EbankAgent(ChatClient.Builder builder, ChatMemory chatMemory, ToolCallbackProvider toolCallbackProvider) {
        this.chatClient = builder
                .defaultSystem("""
                        Tu es l'assistant de la banque eBank.
                        Tu réponds uniquement aux questions sur les clients et les comptes bancaires,
                        en utilisant les outils disponibles.
                        Si la question ne concerne pas les clients ou les comptes,
                        ou si tu ne trouves pas l'information, réponds simplement : « Je ne sais pas ».
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(toolCallbackProvider)
                .build();
    }
    public String chat(String query) {
        return chatClient.prompt(query)
                .advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, "default"))
                .call()
                .content();
    }
}