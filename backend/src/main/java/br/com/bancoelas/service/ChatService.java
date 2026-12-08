package br.com.bancoelas.service;

import br.com.bancoelas.dto.ChatRequest;
import br.com.bancoelas.dto.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    static final String MENSAGEM_SEM_CHAVE =
            "Oi! Sou a Elô. No momento meu atendimento inteligente está sem chave de acesso configurada "
                    + "(GROQ_API_KEY). Se precisar de proteção urgente contra um golpe, bloqueie sua conta "
                    + "imediatamente e procure os canais oficiais do Banco Elas.";

    static final String MENSAGEM_INDISPONIVEL =
            "Oi! Sou a Elô. No momento estou com uma instabilidade para responder por aqui. "
                    + "Tente novamente em instantes ou, em caso de suspeita de golpe, bloqueie sua conta "
                    + "imediatamente pelos canais oficiais do Banco Elas.";

    private final ChatClient chatClient;
    private final String apiKey;

    @Autowired
    public ChatService(
            ChatClient.Builder chatClientBuilder,
            @Value("${spring.ai.openai.api-key:}") String apiKey) {
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .maxMessages(20)
                .build();

        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
        this.apiKey = apiKey;
    }

    ChatService(ChatClient chatClient) {
        this(chatClient, "test-key");
    }

    ChatService(ChatClient chatClient, String apiKey) {
        this.chatClient = chatClient;
        this.apiKey = apiKey;
    }

    public ChatResponse conversar(ChatRequest request) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("Atendimento da Elô indisponível: GROQ_API_KEY não configurada.");
            return new ChatResponse(request.conversaId(), MENSAGEM_SEM_CHAVE);
        }

        try {
            String resposta = chatClient.prompt()
                    .user(request.mensagem())
                    .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, request.conversaId()))
                    .call()
                    .content();

            if (resposta == null || resposta.isBlank()) {
                return new ChatResponse(request.conversaId(), MENSAGEM_INDISPONIVEL);
            }
            return new ChatResponse(request.conversaId(), resposta);
        } catch (Exception ex) {
            log.warn("Erro ao consultar a assistente Elô na conversa {}: {}", request.conversaId(), ex.getMessage());
            return new ChatResponse(request.conversaId(), MENSAGEM_INDISPONIVEL);
        }
    }
}
