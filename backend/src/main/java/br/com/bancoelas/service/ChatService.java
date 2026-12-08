package br.com.bancoelas.service;

import br.com.bancoelas.dto.ChatRequest;
import br.com.bancoelas.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável pela comunicação com a assistente virtual Elô via Spring AI.
 */
@Service
public class ChatService {

    private final ChatClient chatClient;

    @Autowired
    public ChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public ChatResponse conversar(ChatRequest request) {
        String resposta = chatClient.prompt()
                .user(request.mensagem())
                .call()
                .content();

        return new ChatResponse(request.conversaId(), resposta);
    }
}
