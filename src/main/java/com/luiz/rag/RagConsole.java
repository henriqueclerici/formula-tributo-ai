package com.luiz.rag;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class RagConsole implements CommandLineRunner {

    private static final int MENSAGENS_NA_BUSCA = 3;

    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    private final String instrucoes;

    private String conversaId = UUID.randomUUID().toString();
    private final List<String> mensagensUsuario = new ArrayList<>();

    public RagConsole(VectorStore vectorStore,
                      ChatClient.Builder builder,
                      ChatMemory chatMemory,
                      @Value("classpath:instrucoes-formulas.md") Resource instrucoes) throws Exception {
        this.vectorStore = vectorStore;
        this.instrucoes = instrucoes.getContentAsString(StandardCharsets.UTF_8);
        this.chatClient = builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Assistente de fórmulas pronto. '/nova' inicia outra conversa, 'sair' encerra.");

        while (true) {
            System.out.print("\nVocê: ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String entrada = scanner.nextLine().trim();
            if (entrada.equalsIgnoreCase("sair")) {
                break;
            }
            if (entrada.equalsIgnoreCase("/nova")) {
                conversaId = UUID.randomUUID().toString();
                mensagensUsuario.clear();
                System.out.println("[Nova conversa iniciada]");
                continue;
            }
            if (entrada.isBlank()) {
                continue;
            }

            mensagensUsuario.add(entrada);
            System.out.println("\nAssistente: " + responder(entrada));
        }
    }

    private String responder(String mensagem) {
        String consulta = mensagensUsuario
                .subList(Math.max(0, mensagensUsuario.size() - MENSAGENS_NA_BUSCA), mensagensUsuario.size())
                .stream()
                .collect(Collectors.joining(" "));

        List<Document> trechos = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(consulta)
                        .topK(2)
                        //.similarityThreshold(0.6)
                        .build());

        System.out.println("\n[Busca] " + consulta);
        for (Document trecho : trechos) {
            System.out.printf("  score=%.3f | %s%n", trecho.getScore(), trecho.getMetadata().get("secao"));
        }

        String contexto = trechos.isEmpty()
                ? "(nenhum trecho relevante encontrado)"
                : trechos.stream().map(Document::getText).collect(Collectors.joining("\n\n---\n\n"));

        String resposta = chatClient.prompt()
                .system(instrucoes + "\n\n# CONTEXTO\n\n" + contexto + "\n\n/no_think")
                .user(mensagem)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversaId))
                .call()
                .content();

        // Garantia: remove o bloco de raciocínio do Qwen3, se ele vier no texto
        return resposta == null ? "" : resposta.replaceAll("(?s)<think>.*?</think>", "").trim();
    }
}