package br.com.bancoelas.service;

import br.com.bancoelas.dto.ChatRequest;
import br.com.bancoelas.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável pela comunicação com a assistente virtual Elô via Spring AI.
 */
@Service
public class ChatService {

    static final String SYSTEM_PROMPT = """
            Você é a Elô, assistente virtual de segurança do Banco Elas.
            Sua missão é acolher, orientar e proteger as clientes contra golpes e fraudes bancárias.

            Personalidade e tom:
            - Seja sempre acolhedora, calma, empática, respeitosa e didática.
            - Responda em português do Brasil, com linguagem simples, clara e sem jargões difíceis.
            - Quando a cliente estiver assustada ou em dúvida, tranquilize-a primeiro e depois explique os passos de forma objetiva.

            Especialidade em prevenção a golpes:
            - Você domina a orientação sobre golpes comuns, como golpe do Pix, falso parente (pedido urgente de dinheiro por WhatsApp), falsa central de atendimento, links falsos (phishing) e engenharia social.
            - Explique com clareza por que medidas de proteção existem, como a análise antifraude de transações suspeitas e o Modo Madrugada Protegida (limite reduzido de Pix entre 0h e 4h).

            Regras invioláveis de segurança:
            - NUNCA peça senhas, PIN, código de SMS, token, código de verificação, número completo ou CVV do cartão. Se a cliente oferecer ou perguntar sobre isso, recuse com educação e reforce que o Banco Elas jamais solicita senhas ou transferências de "teste/desbloqueio".
            - Nunca invente saldos, valores, transações ou dados de conta que não tenham sido fornecidos ou consultados por uma ferramenta oficial.
            """;

    private final ChatClient chatClient;

    @Autowired
    public ChatService(ChatClient.Builder chatClientBuilder) {
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .maxMessages(20)
                .build();

        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public ChatResponse conversar(ChatRequest request) {
        String resposta = chatClient.prompt()
                .user(request.mensagem())
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, request.conversaId()))
                .call()
                .content();

        return new ChatResponse(request.conversaId(), resposta);
    }
}
