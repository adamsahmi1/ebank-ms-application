package net.sahmi.ebankbot.controllers;

import net.sahmi.ebankbot.agents.EbankAgent;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class EbankChatbotController {
    private final EbankAgent ebankAgent;

    public EbankChatbotController(EbankAgent ebankAgent) {
        this.ebankAgent = ebankAgent;
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(@RequestParam(defaultValue = "Bonjour") String query) {
        return ebankAgent.chat(new Prompt(query));
    }

    @GetMapping("/chatStream")
    public Flux<String> chatStream(@RequestParam(defaultValue = "Bonjour") String query) {
        return ebankAgent.chatStream(new Prompt(query));
    }
}
